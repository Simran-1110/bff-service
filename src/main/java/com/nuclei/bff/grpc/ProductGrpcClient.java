package com.nuclei.bff.grpc;

import com.nuclei.bff.services.IProductService;
import com.nuclei.bff.mappers.GrpcErrorMapper;
import com.nuclei.bff.dto.ProductDto;
import com.nuclei.bff.mappers.ProductMapper;
import com.nuclei.product.v1.messages.CreateProductRequest;
import com.nuclei.product.v1.messages.DeleteProductRequest;
import com.nuclei.product.v1.messages.GetProductRequest;
import com.nuclei.product.v1.messages.ListProductsRequest;
import com.nuclei.product.v1.messages.Product;
import com.nuclei.product.v1.messages.UpdateProductRequest;
import com.nuclei.product.v1.services.ProductServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ProductGrpcClient implements IProductService {

  private final ManagedChannel productChannel;
  private final ProductMapper productMapper;

  private ProductServiceGrpc.ProductServiceBlockingStub stub() {
    return ProductServiceGrpc.newBlockingStub(productChannel);
  }

  @Override
  public ProductDto create(final ProductDto in) {
    try {
      final CreateProductRequest request = productMapper.toCreateProductRequest(in);
      final Product out = stub().createProduct(request).getProduct();
      return productMapper.toProductView(out);
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public ProductDto get(final String id) {
    try {
      final GetProductRequest request = productMapper.toGetProductRequest(id);
      return productMapper.toProductView(stub().getProduct(request).getProduct());
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public ProductDto update(final String id,
                           final ProductDto in) {
    try {
      final UpdateProductRequest request = productMapper.toUpdateProductRequest(id, in);
      final Product out = stub().updateProduct(request).getProduct();
      return productMapper.toProductView(out);
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public boolean delete(final String id) {
    try {
      final DeleteProductRequest request = productMapper.toDeleteProductRequest(id);
      return stub().deleteProduct(request).getSuccess();
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public List<ProductDto> list(final Integer page,
                               final Integer pageSize,
                               final Boolean onlyAvailable) {
    try {
      final ListProductsRequest request = productMapper.toListProductsRequest(page, pageSize, onlyAvailable);
      return productMapper.toProductViewList(stub().listProducts(request).getProductsList());
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public List<ProductDto> list(final Integer page,
                               final Integer pageSize,
                               final Boolean onlyAvailable,
                               final Double minPrice,
                               final Double maxPrice,
                               final String currency) {
    try {
      final ListProductsRequest request = productMapper.toListProductsRequest(page, pageSize, onlyAvailable, minPrice, maxPrice, currency);
      return productMapper.toProductViewList(stub().listProducts(request).getProductsList());
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }
}
