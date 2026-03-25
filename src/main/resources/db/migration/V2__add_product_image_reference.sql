ALTER TABLE model_image
    ADD CONSTRAINT fk_model_image_product_model
        FOREIGN KEY (product_model_id)
            REFERENCES product_model (id)
            ON DELETE CASCADE;