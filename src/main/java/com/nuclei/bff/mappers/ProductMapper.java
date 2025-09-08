package com.nuclei.bff.mappers;

import com.nuclei.bff.dto.ProductView;
import com.nuclei.product.v1.messages.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ProductMapper {

    /**
     * Maps Product gRPC message to ProductView DTO
     * @param product The gRPC Product message
     * @return ProductView DTO object
     */
    public ProductView toProductView(Product product) {
        ProductView view = new ProductView();
        view.setId(product.getId());
        view.setName(product.getName());
        view.setDescription(product.getDescription());
        view.setPrice(product.getPrice().getAmount()); // Amount is already in major units
        view.setCurrency(product.getPrice().getCurrency());
        view.setStockQuantity(product.getStockQuantity());
        view.setStatus(product.getStatus().name());
        view.setVersion(product.getVersion());
        view.setCreatedAt(product.getCreatedAt());
        view.setUpdatedAt(product.getUpdatedAt());
        return view;
    }

    /**
     * Maps a list of Product gRPC messages to a list of ProductView DTOs
     * @param products The list of gRPC Product messages
     * @return List of ProductView DTO objects
     */
    public List<ProductView> toProductViewList(List<Product> products) {
        return products.stream()
                .map(this::toProductView)
                .collect(Collectors.toList());
    }

    /**
     * Builds RequestProduct from ProductView DTO
     * @param productView The ProductView DTO
     * @return RequestProduct object
     */
    public RequestProduct toRequestProduct(ProductView productView) {
        RequestProduct.Builder builder = RequestProduct.newBuilder()
                .setName(productView.getName())
                .setPrice(Money.newBuilder()
                        .setAmount(productView.getPrice())
                        .setCurrency(productView.getCurrency())
                        .build())
                .setStockQuantity(productView.getStockQuantity())
                .setStatus(ProductStatus.valueOf(productView.getStatus()));
        
        if (productView.getDescription() != null) {
            builder.setDescription(productView.getDescription());
        }
        
        return builder.build();
    }

    /**
     * Builds CreateProductRequest from ProductView DTO
     * @param productView The ProductView DTO
     * @return CreateProductRequest object
     */
    public CreateProductRequest toCreateProductRequest(ProductView productView) {
        return CreateProductRequest.newBuilder()
                .setProduct(toRequestProduct(productView))
                .build();
    }

    /**
     * Builds GetProductRequest from product ID
     * @param id The product ID
     * @return GetProductRequest object
     */
    public GetProductRequest toGetProductRequest(String id) {
        return GetProductRequest.newBuilder()
                .setId(id)
                .build();
    }

    /**
     * Builds UpdateProductRequest from product ID and ProductView DTO
     * @param id The product ID
     * @param productView The ProductView DTO with updated fields
     * @return UpdateProductRequest object
     */
    public UpdateProductRequest toUpdateProductRequest(String id, ProductView productView) {
        UpdateProductRequest.Builder builder = UpdateProductRequest.newBuilder()
                .setId(id);
        
        if (productView.getDescription() != null) {
            builder.setDescription(productView.getDescription());
        }
        if (productView.getPrice() != null && productView.getCurrency() != null) {
            builder.setPrice(Money.newBuilder()
                    .setAmount(productView.getPrice())
                    .setCurrency(productView.getCurrency())
                    .build());
        }
        if (productView.getStockQuantity() != null) {
            builder.setStockQuantity(productView.getStockQuantity());
        }
        if (productView.getStatus() != null) {
            builder.setStatus(ProductStatus.valueOf(productView.getStatus()));
        }
        if (productView.getVersion() != null) {
            builder.setExpectedVersion(productView.getVersion());
        }
        
        return builder.build();
    }

    /**
     * Builds DeleteProductRequest from product ID
     * @param id The product ID
     * @return DeleteProductRequest object
     */
    public DeleteProductRequest toDeleteProductRequest(String id) {
        return DeleteProductRequest.newBuilder()
                .setId(id)
                .build();
    }

    /**
     * Builds ListProductsRequest from pagination and availability filter
     * @param page The page number (optional)
     * @param pageSize The page size (optional)
     * @param onlyAvailable The availability filter (optional)
     * @return ListProductsRequest object
     */
    public ListProductsRequest toListProductsRequest(Integer page, Integer pageSize, Boolean onlyAvailable) {
        ListProductsRequest.Builder builder = ListProductsRequest.newBuilder();
        
        if (page != null) {
            builder.setPage(page);
        }
        if (pageSize != null) {
            builder.setPageSize(pageSize);
        }
        if (onlyAvailable != null) {
            builder.setOnlyAvailable(onlyAvailable);
        }
        
        return builder.build();
    }
}
