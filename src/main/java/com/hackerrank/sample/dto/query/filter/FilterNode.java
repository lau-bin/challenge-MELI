package com.hackerrank.sample.dto.query.filter;

import com.hackerrank.sample.dto.query.QueryableModelAttribute;

import java.util.List;

public sealed interface FilterNode permits FilterNode.FilterGroup, FilterNode.AttributeFilterNode, FilterNode.SpecFilterNode {
    boolean isValidCombination();

    record AttributeFilterNode(
            QueryableModelAttribute attribute,
            FilterOperation op,
            FilterNodeValue value
    ) implements FilterNode {
        public boolean isValidCombination() {
            return op.supportsValue(value) && attribute().supportsOperation(op);
        }
    }

    record SpecFilterNode(
            String specPath,
            FilterOperation op,
            FilterNodeValue value
    ) implements FilterNode {
        public boolean isValidCombination() {
            return op.supportsValue(value);
        }
    }

    record FilterGroup(
            LogicalOperator operator,
            List<FilterNode> children
    ) implements FilterNode {
        public boolean isValidCombination(){
            return true;
        }
    }
}
