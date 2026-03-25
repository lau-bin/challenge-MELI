package com.hackerrank.sample.service.impl;

import com.hackerrank.sample.dto.PageDataDto;
import com.hackerrank.sample.dto.list.ListItemAttributeDto;
import com.hackerrank.sample.dto.list.ListItemDto;
import com.hackerrank.sample.dto.list.ModelFilterRsqlParser;
import com.hackerrank.sample.dto.list.ModelListComparisonDto;
import com.hackerrank.sample.dto.matrix.ModelMatrixComparisonDto;
import com.hackerrank.sample.dto.query.InternalModelComparisonMatrixQuery;
import com.hackerrank.sample.dto.query.InternalModelComparisonSearchQuery;
import com.hackerrank.sample.dto.query.ModelComparisonSearchQuery;
import com.hackerrank.sample.dto.query.rank.RankingCriteriaMapper;
import com.hackerrank.sample.model.ModelAttribute;
import com.hackerrank.sample.repository.ProductModelRepository;
import com.hackerrank.sample.repository.ProductModelScoringRepository;
import com.hackerrank.sample.service.GetComparisonListQueryHandler;
import lombok.RequiredArgsConstructor;
import org.hibernate.query.Page;
import org.springframework.boot.autoconfigure.data.web.SpringDataWebProperties;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GetComparisonListQueryHandlerImpl implements GetComparisonListQueryHandler {
    private final ProductModelRepository modelRepository;
    private final ModelFilterRsqlParser modelFilterRsqlParser;


    @Override
    @Transactional(readOnly = true)
    public ModelListComparisonDto getComparisonList(ModelComparisonSearchQuery dto) {
        InternalModelComparisonSearchQuery query = new InternalModelComparisonSearchQuery(
                Utils.safeList(dto.rankingCriteria()).stream()
                        .map(RankingCriteriaMapper::toInternal)
                        .toList(),
                Utils.safeList(dto.tieBreakingOrder()), // TODO use tie breaking in scoring
                Utils.safeList(dto.includeAttributes()),
                Utils.safeList(dto.includeCustomAttributes()),
                modelFilterRsqlParser.parse(dto.filter()),
                dto.includeInsights(), // TODO implement insights
                PageRequest.of(dto.pageNumber(), dto.pageSize())
        );
        PageDataDto scoredModels;
        scoredModels = modelRepository.findAllScored(query.filterNode(), query.rankingCriteria(), query.pageable());

        return new ModelListComparisonDto(
                new PageImpl<>(
                        scoredModels.content().stream().map(el -> new ListItemDto(
                                el.model().getId(),
                                Utils.buildModelSlug(
                                        el.model().getId(), el.model().getName(), el.model().getBrand().getName(),
                                        el.model().getCustomAttributes()
                                ),
                                el.model().getName(), el.model().getShortDescription(), el.model().getDescription(),
                                el.model().getBrand().getName(), el.model().getBrand().getCode(),
                                el.model().getPrice(), el.model().getCurrencyCode(),
                                Utils.imageUrl(el.model().getPrimaryImage()),
                                el.model().getImages().stream().map(Utils::imageUrl).toList(),
                                Utils.imageUrl(el.model().getThumbnail()),
                                el.model().getRating(), el.model().getReleaseDate(),
                                el.model().getCondition(), el.model().getAvailability().getStockQuantity(),
                                el.model().getCustomAttributes().stream().collect(Collectors.toMap(
                                        key -> key.getAttributeDefinition().getCode(),
                                        attr -> new ListItemAttributeDto(
                                                attr.getId(), attr.getAttributeDefinition().getCode(), attr.getAttributeDefinition().getName(),
                                                attr.getAttributeDefinition().getUnit(), attr.getValue(), attr.getAttributeDefinition().isComparable()
                                        ))))
                        ).toList(),
                        scoredModels.pageable(), scoredModels.total()
                ),
                null
        );
    }
}
