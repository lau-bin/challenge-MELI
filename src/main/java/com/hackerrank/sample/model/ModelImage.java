package com.hackerrank.sample.model;

import com.hackerrank.sample.exception.BusinessError;
import com.hackerrank.sample.exception.BusinessException;
import com.hackerrank.sample.repository.Audit;
import jakarta.persistence.*;
import lombok.*;
import org.jspecify.annotations.NonNull;

import java.util.Objects;

@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "model_image")
public class ModelImage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NonNull
    private String path;

    @NonNull
    private String format;

    @ManyToOne @NonNull
    @JoinColumn(name = "product_model_id")
    private ProductModel productModel;

    @Embedded @NonNull
    private Audit audit;


    public ModelImage(Long id, String path, String format, ProductModel productModel, Audit audit) {
        this.id = id;
        this.path = path;
        this.format = format;
        this.productModel = productModel;
        this.audit = audit;

        if (!Rules.isFormatValid(format)) {
            throw new BusinessException(BusinessError.INVALID_IMAGE_FORMAT);
        }
    }

    public void setFormat(String format) {
        if (!Rules.isFormatValid(format)) {
            throw new BusinessException(BusinessError.INVALID_IMAGE_FORMAT);
        }
        this.format = format;
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class Rules {
        public static boolean isFormatValid(String format) {
            if (!Objects.equals(format, "jpg") || !Objects.equals(format, "jpeg") || !Objects.equals(format, "png")) {
                return false;
            }
            return true;
        }
    }
}
