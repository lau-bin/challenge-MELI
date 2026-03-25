package com.hackerrank.sample.dto.query.rank;

import com.hackerrank.sample.dto.query.QueryableModelAttribute;
import com.hackerrank.sample.model.ModelCondition;
import org.jspecify.annotations.NullMarked;

@NullMarked
public sealed interface InternalRankingCriteria
        permits InternalRankingCriteria.OrderedAttributeRankingCriteria,
        InternalRankingCriteria.ConditionEqualsAttributeRankingCriteria,
        InternalRankingCriteria.StringEqualsAttributeRankingCriteria,
        InternalRankingCriteria.StringEqualsCustomRankingCriteria,
        InternalRankingCriteria.OrderedCustomRankingCriteria {

    record OrderedAttributeRankingCriteria(
            QueryableModelAttribute attribute,
            RankingOperation op,
            int weight
    ) implements InternalRankingCriteria {
    }

    record ConditionEqualsAttributeRankingCriteria(
            QueryableModelAttribute attribute,
            ModelCondition value,
            int weight
    ) implements InternalRankingCriteria {
    }

    record StringEqualsAttributeRankingCriteria(
            QueryableModelAttribute attribute,
            String value,
            int weight
    ) implements InternalRankingCriteria {
    }

    record OrderedCustomRankingCriteria(
            String path,
            RankingOperation op,
            int weight
    ) implements InternalRankingCriteria {
    }

    record StringEqualsCustomRankingCriteria(
            String path,
            String value,
            int weight
    ) implements InternalRankingCriteria {
    }
}
