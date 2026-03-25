package com.hackerrank.sample.repository.impl;

import com.hackerrank.sample.dto.PageDataDto;
import com.hackerrank.sample.dto.ScoredProductModelDto;
import com.hackerrank.sample.dto.query.QueryableModelAttribute;
import com.hackerrank.sample.dto.query.filter.FilterNode;
import com.hackerrank.sample.dto.query.rank.InternalRankingCriteria;
import com.hackerrank.sample.exception.BadRequestException;
import com.hackerrank.sample.model.ProductModel;
import com.hackerrank.sample.repository.ProductModelScoringRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProductModelScoringRepositoryImpl implements ProductModelScoringRepository {

    @PersistenceContext
    private EntityManager entityManager;
    private final FilterSqlBuilder filterSqlBuilder;

    @Override
    public PageDataDto findAllScored(
            @Nullable FilterNode filters,
            List<InternalRankingCriteria> rankingCriteria,
            Pageable pageable
    ) {
        if (rankingCriteria == null || rankingCriteria.isEmpty()) {
            return findUnrankedPage(filters, pageable);
        }

        NativeQueryParts parts = buildNativeQuery(filters, rankingCriteria, pageable);

        @SuppressWarnings("unchecked")
        List<Object[]> rawRows = entityManager
                .createNativeQuery(parts.sql())
                .unwrap(org.hibernate.query.NativeQuery.class)
                .setProperties(parts.parameters())
                .getResultList();

        List<ScoredModelRow> scoredRows = rawRows.stream()
                .map(row -> new ScoredModelRow(
                        ((Number) row[0]).longValue(),
                        ((Number) row[1]).doubleValue()
                ))
                .toList();

        long total = countTotalRows(filters);

        if (scoredRows.isEmpty()) {
            return new PageDataDto(List.of(), pageable, total);
        }

        List<Long> pageIds = scoredRows.stream()
                .map(ScoredModelRow::modelId)
                .toList();

        Map<Long, Double> scoreById = scoredRows.stream()
                .collect(Collectors.toMap(
                        ScoredModelRow::modelId,
                        ScoredModelRow::score
                ));

        @SuppressWarnings("UnusedAssignment")
        List<ProductModel> pageModels = entityManager.createQuery("""
                        select distinct pm
                        from ProductModel pm
                        left join fetch pm.brand
                        left join fetch pm.primaryImage
                        left join fetch pm.thumbnail
                        left join fetch pm.customAttributes ca
                        left join fetch ca.attributeDefinition
                        where pm.id in :ids
                        """, ProductModel.class)
                .setParameter("ids", pageIds)
                .getResultList();
        pageModels = entityManager.createQuery("""
                        select distinct pm
                        from ProductModel pm
                        left join fetch pm.images
                        where pm.id in :ids
                        """, ProductModel.class)
                .setParameter("ids", pageIds)
                .getResultList();

        Map<Long, ProductModel> modelById = pageModels.stream()
                .collect(Collectors.toMap(ProductModel::getId, Function.identity()));

        List<ScoredProductModelDto> content = pageIds.stream()
                .map(id -> {
                    ProductModel model = modelById.get(id);
                    if (model == null) {
                        return null;
                    }
                    return new ScoredProductModelDto(model, scoreById.get(id));
                })
                .filter(Objects::nonNull)
                .toList();

        return new PageDataDto(content, pageable, total);
    }

    private PageDataDto findUnrankedPage(@Nullable FilterNode filters, Pageable pageable) {
        FilterSqlBuilder.FilterSqlParts filterParts = filterSqlBuilder.build(filters, "pm");

        long total = ((Number) entityManager.createNativeQuery("""
                        select count(*)
                        from product_model pm
                        where pm.deleted_at is null
                        """ + filterParts.sql())
                .unwrap(org.hibernate.query.NativeQuery.class)
                .setProperties(filterParts.parameters())
                .getSingleResult()).longValue();

        String orderBy = pageable.getSort().isSorted()
                ? toOrderByClause(pageable.getSort(), "pm")
                : " order by pm.id asc";

        @SuppressWarnings("unchecked")
        List<Number> ids = entityManager.createNativeQuery("""
                        select pm.id
                        from product_model pm
                        where pm.deleted_at is null
                        """ + filterParts.sql() + orderBy + """
                        limit :limit offset :offset
                        """)
                .unwrap(org.hibernate.query.NativeQuery.class)
                .setProperties(filterParts.parameters())
                .setParameter("limit", pageable.getPageSize())
                .setParameter("offset", pageable.getOffset())
                .getResultList();

        List<Long> pageIds = ids.stream().map(Number::longValue).toList();
        if (pageIds.isEmpty()) {
            return new PageDataDto(List.of(), pageable, total);
        }

        @SuppressWarnings("UnusedAssignment")
        List<ProductModel> models = entityManager.createQuery("""
                        select distinct pm
                        from ProductModel pm
                        left join fetch pm.brand
                        left join fetch pm.primaryImage
                        left join fetch pm.thumbnail
                        left join fetch pm.customAttributes ca
                        left join fetch ca.attributeDefinition
                        where pm.id in :ids
                        """, ProductModel.class)
                .setParameter("ids", pageIds)
                .getResultList();
        models = entityManager.createQuery("""
                        select distinct pm
                        from ProductModel pm
                        left join fetch pm.images
                        where pm.id in :ids
                        """, ProductModel.class)
                .setParameter("ids", pageIds)
                .getResultList();

        Map<Long, ProductModel> modelById = models.stream()
                .collect(Collectors.toMap(ProductModel::getId, Function.identity()));

        List<ScoredProductModelDto> content = pageIds.stream()
                .map(modelById::get)
                .filter(Objects::nonNull)
                .map(model -> new ScoredProductModelDto(model, 0.0))
                .toList();

        return new PageDataDto(content, pageable, total);
    }

    private long countTotalRows(@Nullable FilterNode filters) {
        CountQueryParts countParts = buildCountQuery(filters);

        Object result = entityManager
                .createNativeQuery(countParts.sql())
                .unwrap(org.hibernate.query.NativeQuery.class)
                .setProperties(countParts.parameters())
                .getSingleResult();

        return ((Number) result).longValue();
    }

    private NativeQueryParts buildNativeQuery(
            @Nullable FilterNode filters,
            List<InternalRankingCriteria> criteria,
            Pageable pageable
    ) {
        StringBuilder sql = new StringBuilder();
        Map<String, Object> params = new HashMap<>();
        List<String> ctes = new ArrayList<>();
        List<String> scoreExpressions = new ArrayList<>();

        FilterSqlBuilder.FilterSqlParts filterParts = filterSqlBuilder.build(filters, "pm");
        params.putAll(filterParts.parameters());

        sql.append("""
                with base as (
                    select
                        pm.id,
                        pm.price,
                        pm.rating,
                        pm.release_date,
                        pm.condition,
                        pm.brand_id
                    from product_model pm
                    where pm.deleted_at is null
                """);
        sql.append(filterParts.sql());
        sql.append("""
                )
                """);

        for (int i = 0; i < criteria.size(); i++) {
            int idx = i + 1;
            InternalRankingCriteria criterion = criteria.get(i);

            BuiltCriterion built = switch (criterion) {
                case InternalRankingCriteria.OrderedAttributeRankingCriteria c ->
                        buildOrderedAttributeCriterion(idx, c, params);
                case InternalRankingCriteria.ConditionEqualsAttributeRankingCriteria c ->
                        buildConditionEqualsCriterion(idx, c, params);
                case InternalRankingCriteria.StringEqualsAttributeRankingCriteria c ->
                        buildStringEqualsAttributeCriterion(idx, c, params);
                case InternalRankingCriteria.StringEqualsCustomRankingCriteria c ->
                        buildStringEqualsCustomCriterion(idx, c, params);
                case InternalRankingCriteria.OrderedCustomRankingCriteria c ->
                        buildOrderedCustomCriterion(idx, c, params);
            };

            ctes.add(",\n" + built.cteSql());
            scoreExpressions.add(built.scoreExpression());
        }

        for (String cte : ctes) {
            sql.append(cte);
        }

        sql.append("""
                
                select
                    b.id,
                """);
        sql.append(String.join(" + ", scoreExpressions));
        sql.append("""
                 as total_score
                from base b
                """);

        for (int i = 0; i < criteria.size(); i++) {
            int idx = i + 1;
            sql.append("left join c").append(idx).append(" on c").append(idx).append(".model_id = b.id\n");
        }

        sql.append("""
                order by total_score desc, b.id asc
                limit :limit offset :offset
                """);

        params.put("limit", pageable.getPageSize());
        params.put("offset", pageable.getOffset());

        return new NativeQueryParts(sql.toString(), params);
    }

    private CountQueryParts buildCountQuery(@Nullable FilterNode filters) {
        FilterSqlBuilder.FilterSqlParts filterParts = filterSqlBuilder.build(filters, "pm");

        String sql = """
                with base as (
                    select
                        pm.id
                    from product_model pm
                    where pm.deleted_at is null
                """ + filterParts.sql() + """
                )
                select count(*)
                from base b
                """;

        return new CountQueryParts(sql, filterParts.parameters());
    }

    private BuiltCriterion buildOrderedAttributeCriterion(
            int idx,
            InternalRankingCriteria.OrderedAttributeRankingCriteria c,
            Map<String, Object> params
    ) {
        String column = switch (c.attribute()) {
            case PRICE -> "b.price";
            case RATING -> "b.rating";
            case RELEASE_DATE -> "b.release_date";
            default -> throw new BadRequestException("Unsupported ordered attribute: " + c.attribute());
        };

        String direction = switch (c.op()) {
            case PREFER_HIGHER -> "desc";
            case PREFER_LOWER -> "asc";
            default -> throw new BadRequestException("Unsupported operation: " + c.op());
        };

        String weightParam = "w" + idx;
        params.put(weightParam, c.weight());

        String cte = """
                c%d as (
                    select
                        y.model_id,
                        case
                            when y.value_for_rank is null then 0.0
                            when y.max_rank = 1 then :%s
                            else :%s * ((y.max_rank - y.rnk + 1.0) / y.max_rank)
                        end as score
                    from (
                        select
                            x.*,
                            max(x.rnk) over () as max_rank
                        from (
                            select
                                b.id as model_id,
                                %s as value_for_rank,
                                dense_rank() over (order by %s %s nulls last) as rnk
                            from base b
                        ) x
                    ) y
                )
                """.formatted(idx, weightParam, weightParam, column, column, direction);

        return new BuiltCriterion(cte, "coalesce(c%d.score, 0.0)".formatted(idx));
    }

    private BuiltCriterion buildConditionEqualsCriterion(
            int idx,
            InternalRankingCriteria.ConditionEqualsAttributeRankingCriteria c,
            Map<String, Object> params
    ) {
        if (c.attribute() != QueryableModelAttribute.CONDITION) {
            throw new BadRequestException("Condition-equals only supports CONDITION");
        }

        String valueParam = "v" + idx;
        String weightParam = "w" + idx;

        params.put(valueParam, c.value().name());
        params.put(weightParam, c.weight());

        String cte = """
                c%d as (
                    select
                        b.id as model_id,
                        case
                            when b.condition = :%s then :%s
                            else 0.0
                        end as score
                    from base b
                )
                """.formatted(idx, valueParam, weightParam);

        return new BuiltCriterion(cte, "coalesce(c%d.score, 0.0)".formatted(idx));
    }

    private BuiltCriterion buildStringEqualsAttributeCriterion(
            int idx,
            InternalRankingCriteria.StringEqualsAttributeRankingCriteria c,
            Map<String, Object> params
    ) {
        String valueParam = "v" + idx;
        String weightParam = "w" + idx;

        params.put(valueParam, c.value());
        params.put(weightParam, c.weight());

        String cte = switch (c.attribute()) {
            case BRAND -> """
                    c%d as (
                        select
                            b.id as model_id,
                            case
                                when br.code = :%s then :%s
                                else 0.0
                            end as score
                        from base b
                        left join brand br on br.id = b.brand_id
                    )
                    """.formatted(idx, valueParam, weightParam);
            default -> throw new BadRequestException(
                    "String-equals attribute not supported: " + c.attribute()
            );
        };

        return new BuiltCriterion(cte, "coalesce(c%d.score, 0.0)".formatted(idx));
    }

    private BuiltCriterion buildStringEqualsCustomCriterion(
            int idx,
            InternalRankingCriteria.StringEqualsCustomRankingCriteria c,
            Map<String, Object> params
    ) {
        String pathParam = "path" + idx;
        String valueParam = "val" + idx;
        String weightParam = "w" + idx;

        params.put(pathParam, c.path());
        params.put(valueParam, c.value());
        params.put(weightParam, c.weight());

        String cte = """
                c%d as (
                    select
                        b.id as model_id,
                        case
                            when ma.attribute_value = :%s then :%s
                            else 0.0
                        end as score
                    from base b
                    left join attribute_definition ad
                        on ad.code = :%s
                    left join model_attribute ma
                        on ma.product_model_id = b.id
                       and ma.definition_id = ad.id
                )
                """.formatted(idx, valueParam, weightParam, pathParam);

        return new BuiltCriterion(cte, "coalesce(c%d.score, 0.0)".formatted(idx));
    }

    private BuiltCriterion buildOrderedCustomCriterion(
            int idx,
            InternalRankingCriteria.OrderedCustomRankingCriteria c,
            Map<String, Object> params
    ) {
        String pathParam = "path" + idx;
        String weightParam = "w" + idx;

        params.put(pathParam, c.path());
        params.put(weightParam, c.weight());

        String direction = switch (c.op()) {
            case PREFER_HIGHER -> "desc";
            case PREFER_LOWER -> "asc";
            default -> throw new BadRequestException("Unsupported operation: " + c.op());
        };

        String cte = """
                c%d as (
                    select
                        y.model_id,
                        case
                            when y.value_for_rank is null then 0.0
                            when y.max_rank = 1 then :%s
                            else :%s * ((y.max_rank - y.rnk + 1.0) / y.max_rank)
                        end as score
                    from (
                        select
                            x.*,
                            max(x.rnk) over () as max_rank
                        from (
                            select
                                b.id as model_id,
                                cast(ma.attribute_value as decimal(38,10)) as value_for_rank,
                                dense_rank() over (
                                    order by cast(ma.attribute_value as decimal(38,10)) %s nulls last
                                ) as rnk
                            from base b
                            left join attribute_definition ad
                                on ad.code = :%s
                            left join model_attribute ma
                                on ma.product_model_id = b.id
                               and ma.definition_id = ad.id
                        ) x
                    ) y
                )
                """.formatted(idx, weightParam, weightParam, direction, pathParam);

        return new BuiltCriterion(cte, "coalesce(c%d.score, 0.0)".formatted(idx));
    }

    private String toOrderByClause(Sort sort, String alias) {
        List<String> clauses = new ArrayList<>();

        for (Sort.Order order : sort) {
            String column = switch (order.getProperty()) {
                case "id" -> alias + ".id";
                case "price" -> alias + ".price";
                case "rating" -> alias + ".rating";
                case "releaseDate" -> alias + ".release_date";
                default -> throw new BadRequestException("Unsupported sort property: " + order.getProperty());
            };
            clauses.add(column + (order.isAscending() ? " asc" : " desc"));
        }

        if (clauses.isEmpty()) {
            return " order by " + alias + ".id asc";
        }

        return " order by " + String.join(", ", clauses);
    }

    private record NativeQueryParts(
            String sql,
            Map<String, Object> parameters
    ) {
    }

    private record CountQueryParts(
            String sql,
            Map<String, Object> parameters
    ) {
    }

    private record BuiltCriterion(
            String cteSql,
            String scoreExpression
    ) {
    }

    private record ScoredModelRow(
            Long modelId,
            double score
    ) {
    }
}