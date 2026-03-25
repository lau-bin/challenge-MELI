package com.hackerrank.sample.service.impl;

import com.hackerrank.sample.model.ModelAttribute;
import com.hackerrank.sample.model.ModelImage;
import com.hackerrank.sample.model.ProductModel;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Utils {
    /**
     * @return Shareable nad CEO friendly slug for a specific model
     */
    public static String buildModelSlug(Long modelId, String modelName, String brandName, List<ModelAttribute> mainAttributes) {
        StringBuilder attributes = new StringBuilder();
        attributes.append(brandName);
        for (var i = 0; i < 5 && i < mainAttributes.size(); i++) {
            var attr = mainAttributes.get(i);
            attributes.append("-");
            attributes.append(attr.getAttributeDefinition().getName());
            if (attr.getValue() != null) {
                attributes.append("-");
                attributes.append(attr.getValue());
                if (attr.getAttributeDefinition().getUnit() != null) {
                    attributes.append("-");
                    attributes.append(attr.getAttributeDefinition().getUnit());
                }
            }

        }
        return String.format("%s-%s/m/%d", normalize(modelName), normalize(attributes.toString()), modelId);
    }

    private static String normalize(String str) {
        if (str.isBlank()) {
            return "";
        }
        // Handle accents
        String normalized = Normalizer.normalize(str, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        normalized = normalized.toLowerCase(Locale.ROOT);
        normalized = normalized.replaceAll("[^a-z0-9]+", "-");
        // Trim dashes and spaces
        normalized = normalized.replaceAll("^[- ]+|[- ]+$", "");
        // Collapse dashes
        normalized = normalized.replaceAll("-{2,}", "-");

        return normalized;
    }

    public static String imageUrl(ModelImage image) {
        return image != null ? image.getPath() : null;
    }

    public static <T> List<T> safeList(List<T> list) {
        return list == null ? List.of() : list;
    }

}
