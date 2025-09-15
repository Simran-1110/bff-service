package com.nuclei.bff.mappers;

import com.nuclei.bff.dto.ProductDto;
import com.nuclei.product.v1.messages.CreateProductRequest;
import com.nuclei.product.v1.messages.DeleteProductRequest;
import com.nuclei.product.v1.messages.GetProductRequest;
import com.nuclei.product.v1.messages.ListProductsRequest;
import com.nuclei.product.v1.messages.Money;
import com.nuclei.product.v1.messages.Product;
import com.nuclei.product.v1.messages.ProductStatus;
import com.nuclei.product.v1.messages.RequestProduct;
import com.nuclei.product.v1.messages.UpdateProductRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ProductMapper {

    /**
     * Maps Product gRPC message to ProductDto DTO
     * @param product The gRPC Product message
     * @return ProductDto DTO object
     */
    public ProductDto toProductView(final Product product) {
        final ProductDto view = new ProductDto();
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
     * Maps a list of Product gRPC messages to a list of ProductDto DTOs
     * @param products The list of gRPC Product messages
     * @return List of ProductDto DTO objects
     */
    public List<ProductDto> toProductViewList(final List<Product> products) {
        return products.stream()
                .map(this::toProductView)
                .collect(Collectors.toList());
    }

    /**
     * Builds RequestProduct from ProductDto DTO
     * @param productDto The ProductDto DTO
     * @return RequestProduct object
     */
    public RequestProduct toRequestProduct(final ProductDto productDto) {
        final RequestProduct.Builder builder = RequestProduct.newBuilder()
                .setName(productDto.getName())
                .setPrice(Money.newBuilder()
                        .setAmount(productDto.getPrice())
                        .setCurrency(productDto.getCurrency())
                        .build())
                .setStockQuantity(productDto.getStockQuantity())
                .setStatus(ProductStatus.valueOf(productDto.getStatus()));
        
        if (productDto.getDescription() != null) {
            builder.setDescription(productDto.getDescription());
        }
        
        return builder.build();
    }

    /**
     * Builds CreateProductRequest from ProductDto DTO
     * @param product The ProductDto DTO
     * @return CreateProductRequest object
     */
    public CreateProductRequest toCreateProductRequest(final ProductDto product) {
        return CreateProductRequest.newBuilder()
                .setProduct(toRequestProduct(product))
                .build();
    }

    /**
     * Builds GetProductRequest from product ID
     * @param id The product ID
     * @return GetProductRequest object
     */
    public GetProductRequest toGetProductRequest(final String id) {
        return GetProductRequest.newBuilder()
                .setId(id)
                .build();
    }

    /**
     * Builds UpdateProductRequest from product ID and ProductDto DTO
     * @param id The product ID
     * @param product The ProductDto DTO with updated fields
     * @return UpdateProductRequest object
     */
    public UpdateProductRequest toUpdateProductRequest(final String id,
                                                       final ProductDto product) {
        final UpdateProductRequest.Builder builder = UpdateProductRequest.newBuilder()
                .setId(id);
        
        if (product.getDescription() != null) {
            builder.setDescription(product.getDescription());
        }
        if (product.getPrice() != null && product.getCurrency() != null) {
            builder.setPrice(Money.newBuilder()
                    .setAmount(product.getPrice())
                    .setCurrency(product.getCurrency())
                    .build());
        }
        if (product.getStockQuantity() != null) {
            builder.setStockQuantity(product.getStockQuantity());
        }
        if (product.getStatus() != null) {
            builder.setStatus(ProductStatus.valueOf(product.getStatus()));
        }
        if (product.getVersion() != null) {
            builder.setExpectedVersion(product.getVersion());
        }
        
        return builder.build();
    }

    /**
     * Builds DeleteProductRequest from product ID
     * @param id The product ID
     * @return DeleteProductRequest object
     */
    public DeleteProductRequest toDeleteProductRequest(final String id) {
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
    public ListProductsRequest toListProductsRequest(final Integer page,
                                                     final Integer pageSize,
                                                     final Boolean onlyAvailable) {
        final ListProductsRequest.Builder builder = ListProductsRequest.newBuilder();
        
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

    /**
     * Builds ListProductsRequest from pagination, availability filter, and price range
     * @param page The page number (optional)
     * @param pageSize The page size (optional)
     * @param onlyAvailable The availability filter (optional)
     * @param minPrice The minimum price filter (optional)
     * @param maxPrice The maximum price filter (optional)
     * @param currency The currency for price filters (optional)
     * @return ListProductsRequest object
     */
    public ListProductsRequest toListProductsRequest(final Integer page,
                                                     final Integer pageSize,
                                                     final Boolean onlyAvailable,
                                                     final Double minPrice,
                                                     final Double maxPrice,
                                                     final String currency) {
        final ListProductsRequest.Builder builder = ListProductsRequest.newBuilder();
        
        if (page != null) {
            builder.setPage(page);
        }
        if (pageSize != null) {
            builder.setPageSize(pageSize);
        }
        if (onlyAvailable != null) {
            builder.setOnlyAvailable(onlyAvailable);
        }
        if (minPrice != null && currency != null) {
            builder.setMinPrice(Money.newBuilder()
                    .setAmount(minPrice)
                    .setCurrency(currency)
                    .build());
        }
        if (maxPrice != null && currency != null) {
            builder.setMaxPrice(Money.newBuilder()
                    .setAmount(maxPrice)
                    .setCurrency(currency)
                    .build());
        }
        
        return builder.build();
    }
}
