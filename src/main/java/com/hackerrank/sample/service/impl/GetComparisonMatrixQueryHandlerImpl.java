package com.hackerrank.sample.service.impl;

import com.hackerrank.sample.dto.matrix.*;
import com.hackerrank.sample.dto.query.InternalModelComparisonMatrixQuery;
import com.hackerrank.sample.dto.query.ModelComparisonMatrixQuery;
import com.hackerrank.sample.dto.query.ModelStandardAttribute;
import com.hackerrank.sample.dto.query.rank.InternalRankingCriteria;
import com.hackerrank.sample.dto.query.rank.RankingCriteriaMapper;
import com.hackerrank.sample.model.AttributeDefinition;
import com.hackerrank.sample.model.ModelAttribute;
import com.hackerrank.sample.model.ModelCondition;
import com.hackerrank.sample.model.ProductModel;
import com.hackerrank.sample.repository.ProductModelRepository;
import com.hackerrank.sample.service.GetComparisonMatrixQueryHandler;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class GetComparisonMatrixQueryHandlerImpl implements GetComparisonMatrixQueryHandler {

    private final ProductModelRepository modelRepository;

    @Override
    @Transactional(readOnly = true)
    public ModelMatrixComparisonDto getComparisonMatrix(ModelComparisonMatrixQuery dto) {
        InternalModelComparisonMatrixQuery query = new InternalModelComparisonMatrixQuery(
                Utils.safeList(dto.rankingCriteria()).stream()
                        .map(RankingCriteriaMapper::toInternal)
                        .toList(),
                Utils.safeList(dto.tieBreakingOrder()), // TODO use tie breaking in scoring
                Utils.safeList(dto.includeAttributes()),
                Utils.safeList(dto.includeCustomAttributes()),
                Utils.safeList(dto.itemIds()),
                dto.includeInsights() // TODO implement insights
        );

        if (query.itemIds().isEmpty()) {
            return new ModelMatrixComparisonDto(List.of(), List.of());
        }

        List<ProductModel> models = modelRepository.findByIdIn(query.itemIds());
        if (models.isEmpty()) {
            return new ModelMatrixComparisonDto(List.of(), List.of());
        }

        List<ComparisonHelper.ScoredModel> scoredModels =
                ComparisonHelper.scoreModels(models, query.rankingCriteria());

        return new ModelMatrixComparisonDto(
                buildMatrixColumns(scoredModels),
                buildMatrixRows(
                        scoredModels,
                        query.includeAttributes(),
                        query.includeSpecs(),
                        query.rankingCriteria()
                )
        );
    }

    private List<MatrixColumnDto> buildMatrixColumns(List<ComparisonHelper.ScoredModel> scoredModels) {
        return scoredModels.stream()
                .map(sm -> new MatrixColumnDto(
                        sm.model().getId(),
                        sm.model().getName(),
                        Utils.imageUrl(sm.model().getThumbnail()),
                        roundScore(sm.score())
                ))
                .toList();
    }

    private Double roundScore(Double score) {
        if (score == null) {
            return null;
        }
        return BigDecimal.valueOf(score)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private List<MatrixRowDto> buildMatrixRows(
            List<ComparisonHelper.ScoredModel> scoredModels,
            List<ModelStandardAttribute> includeAttributes,
            List<String> includeCustomAttributes,
            List<InternalRankingCriteria> rankingCriteria
    ) {
        List<MatrixRowDto> rows = new ArrayList<>();

        for (ModelStandardAttribute attribute : includeAttributes) {
            rows.add(buildStandardAttributeRow(scoredModels, attribute));
        }

        Map<String, AttributeDefinition> customDefinitionsByCode = scoredModels.stream()
                .flatMap(sm -> Utils.safeList(sm.model().getCustomAttributes()).stream())
                .map(ModelAttribute::getAttributeDefinition)
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(
                        AttributeDefinition::getCode,
                        Function.identity(),
                        (a, b) -> a,
                        LinkedHashMap::new
                ));

        for (String code : includeCustomAttributes) {
            AttributeDefinition definition = customDefinitionsByCode.get(code);
            rows.add(buildCustomAttributeRow(scoredModels, code, definition, rankingCriteria));
        }

        return rows;
    }

    private MatrixRowDto buildStandardAttributeRow(
            List<ComparisonHelper.ScoredModel> scoredModels,
            ModelStandardAttribute attribute
    ) {
        List<MatrixCellDto> cells = buildStandardAttributeCells(scoredModels, attribute);

        Integer bestColumnIndex = null;
        Integer worstColumnIndex = null;

        if (attribute.isComparable()) {
            bestColumnIndex = findBestStandardColumnIndex(scoredModels, attribute);
            worstColumnIndex = findWorstStandardColumnIndex(scoredModels, attribute);
        }

        return new MatrixRowDto(
                attribute.name(),
                MatrixRowType.MODEL_ATTRIBUTE,
                cells,
                bestColumnIndex,
                worstColumnIndex,
                attribute.isComparable()
        );
    }

    private MatrixRowDto buildCustomAttributeRow(
            List<ComparisonHelper.ScoredModel> scoredModels,
            String code,
            @Nullable AttributeDefinition definition,
            List<InternalRankingCriteria> rankingCriteria
    ) {
        List<MatrixCellDto> cells = buildCustomAttributeCells(scoredModels, code, definition);

        boolean comparable = definition != null && definition.isComparable();
        Boolean lowerIsBetter = comparable ? findLowerIsBetterForCustom(code, rankingCriteria) : null;

        Integer bestColumnIndex = null;
        Integer worstColumnIndex = null;

        if (comparable) {
            if (Boolean.TRUE.equals(lowerIsBetter)) {
                bestColumnIndex = findCustomExtremeIndex(cells, true);
                worstColumnIndex = findCustomExtremeIndex(cells, false);
            } else if (Boolean.FALSE.equals(lowerIsBetter)){
                bestColumnIndex = findCustomExtremeIndex(cells, false);
                worstColumnIndex = findCustomExtremeIndex(cells, true);
            }
        }

        return new MatrixRowDto(
                code,
                MatrixRowType.CUSTOM_SPEC,
                cells,
                bestColumnIndex,
                worstColumnIndex,
                comparable
        );
    }

    private @Nullable Boolean findLowerIsBetterForCustom(
            String code,
            List<InternalRankingCriteria> rankingCriteria
    ) {
        for (InternalRankingCriteria criterion : rankingCriteria) {
            if (criterion instanceof InternalRankingCriteria.OrderedCustomRankingCriteria c
                    && code.equals(c.path())) {
                return switch (c.op()) {
                    case PREFER_LOWER -> true;
                    case PREFER_HIGHER -> false;
                    case PREFER_EQUALS -> null;
                };
            }
        }
        return null;
    }

    private List<MatrixCellDto> buildStandardAttributeCells(
            List<ComparisonHelper.ScoredModel> scoredModels,
            ModelStandardAttribute attribute
    ) {
        return scoredModels.stream()
                .map(sm -> new MatrixCellDto(
                        sm.model().getId(),
                        formatStandardAttributeValue(sm.model(), attribute),
                        standardAttributeUnit(attribute)
                ))
                .toList();
    }

    private List<MatrixCellDto> buildCustomAttributeCells(
            List<ComparisonHelper.ScoredModel> scoredModels,
            String code,
            @Nullable AttributeDefinition definition
    ) {
        String unit = definition != null ? definition.getUnit() : null;

        return scoredModels.stream()
                .map(sm -> new MatrixCellDto(
                        sm.model().getId(),
                        findCustomAttributeValue(sm.model(), code),
                        unit
                ))
                .toList();
    }

    private @Nullable String findCustomAttributeValue(ProductModel model, String code) {
        return Utils.safeList(model.getCustomAttributes()).stream()
                .filter(attr -> attr.getAttributeDefinition() != null)
                .filter(attr -> code.equals(attr.getAttributeDefinition().getCode()))
                .map(ModelAttribute::getValue)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
    }

    private @Nullable String formatStandardAttributeValue(
            ProductModel model,
            ModelStandardAttribute attribute
    ) {
        return switch (attribute) {
            case PRICE -> model.getPrice() != null ? model.getPrice().toPlainString() : null;
            case RATING -> model.getRating() != null ? model.getRating().toString() : null;
            case RELEASE_DATE -> model.getReleaseDate() != null ? model.getReleaseDate().toString() : null;
            case CONDITION -> model.getCondition() != null ? model.getCondition().name() : null;
            case SHORT_DESCRIPTION -> model.getShortDescription();
            case LONG_DESCRIPTION -> model.getDescription();
            case BRAND -> model.getBrand() != null ? model.getBrand().getCode() : null;
        };
    }

    private @Nullable String standardAttributeUnit(ModelStandardAttribute attribute) {
        return null;
    }

    private @Nullable Integer findBestStandardColumnIndex(
            List<ComparisonHelper.ScoredModel> scoredModels,
            ModelStandardAttribute attribute
    ) {
        return switch (attribute) {
            case PRICE -> findStandardExtremeIndex(scoredModels, attribute, true);
            case RATING, RELEASE_DATE, CONDITION -> findStandardExtremeIndex(scoredModels, attribute, false);
            case SHORT_DESCRIPTION, LONG_DESCRIPTION, BRAND -> null;
        };
    }

    private @Nullable Integer findWorstStandardColumnIndex(
            List<ComparisonHelper.ScoredModel> scoredModels,
            ModelStandardAttribute attribute
    ) {
        return switch (attribute) {
            case PRICE -> findStandardExtremeIndex(scoredModels, attribute, false);
            case RATING, RELEASE_DATE, CONDITION -> findStandardExtremeIndex(scoredModels, attribute, true);
            case SHORT_DESCRIPTION, LONG_DESCRIPTION, BRAND -> null;
        };
    }

    /**
     * Returns null when:
     * - no comparable value exists
     * - or there is a tie for the extreme value
     */
    private @Nullable Integer findStandardExtremeIndex(
            List<ComparisonHelper.ScoredModel> scoredModels,
            ModelStandardAttribute attribute,
            boolean lowerIsBetter
    ) {
        Comparable<?> extremeValue = null;
        Integer extremeIndex = null;
        boolean tie = false;

        for (int i = 0; i < scoredModels.size(); i++) {
            Comparable<?> current = extractComparableStandardValue(scoredModels.get(i).model(), attribute);
            if (current == null) {
                continue;
            }

            if (extremeValue == null) {
                extremeValue = current;
                extremeIndex = i;
                tie = false;
                continue;
            }

            @SuppressWarnings({"rawtypes", "unchecked"})
            int comparison = ((Comparable) current).compareTo(extremeValue);

            if (comparison == 0) {
                tie = true;
                continue;
            }

            boolean replace = lowerIsBetter ? comparison < 0 : comparison > 0;
            if (replace) {
                extremeValue = current;
                extremeIndex = i;
                tie = false;
            }
        }

        return tie ? null : extremeIndex;
    }

    private @Nullable Comparable<?> extractComparableStandardValue(
            ProductModel model,
            ModelStandardAttribute attribute
    ) {
        return switch (attribute) {
            case PRICE -> model.getPrice();
            case RATING -> model.getRating();
            case RELEASE_DATE -> model.getReleaseDate() != null
                    ? model.getReleaseDate().toInstant().toEpochMilli()
                    : null;
            case CONDITION -> model.getCondition() != null
                    ? conditionRank(model.getCondition())
                    : null;
            case SHORT_DESCRIPTION, LONG_DESCRIPTION, BRAND -> null;
        };
    }

    /**
     * Returns null when:
     * - no numeric value exists
     * - or there is a tie for the extreme value
     */
    private @Nullable Integer findCustomExtremeIndex(List<MatrixCellDto> cells, boolean lowerIsBetter) {
        BigDecimal extremeValue = null;
        Integer extremeIndex = null;
        boolean tie = false;

        for (int i = 0; i < cells.size(); i++) {
            BigDecimal current = parseBigDecimal(cells.get(i).value());
            if (current == null) {
                continue;
            }

            if (extremeValue == null) {
                extremeValue = current;
                extremeIndex = i;
                tie = false;
                continue;
            }

            int comparison = current.compareTo(extremeValue);

            if (comparison == 0) {
                tie = true;
                continue;
            }

            boolean replace = lowerIsBetter ? comparison < 0 : comparison > 0;
            if (replace) {
                extremeValue = current;
                extremeIndex = i;
                tie = false;
            }
        }

        return tie ? null : extremeIndex;
    }

    private @Nullable BigDecimal parseBigDecimal(@Nullable String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private int conditionRank(ModelCondition condition) {
        return switch (condition) {
            case NEW -> 3;
            case RECONDITIONED -> 2;
            case USED -> 1;
        };
    }
}