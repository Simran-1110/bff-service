package com.nuclei.bff.grpc;

import com.nuclei.bff.ports.IProductService;
import com.nuclei.bff.util.GrpcErrorMapper;
import com.nuclei.bff.dto.ProductView;
import com.nuclei.bff.mappers.ProductMapper;
import com.nuclei.product.v1.messages.*;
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
  public ProductView create(ProductView in) {
    try {
      CreateProductRequest request = productMapper.toCreateProductRequest(in);
      Product out = stub().createProduct(request).getProduct();
      return productMapper.toProductView(out);
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public ProductView get(String id) {
    try {
      GetProductRequest request = productMapper.toGetProductRequest(id);
      return productMapper.toProductView(stub().getProduct(request).getProduct());
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public ProductView update(String id, ProductView in) {
    try {
      UpdateProductRequest request = productMapper.toUpdateProductRequest(id, in);
      Product out = stub().updateProduct(request).getProduct();
      return productMapper.toProductView(out);
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public boolean delete(String id) {
    try {
      DeleteProductRequest request = productMapper.toDeleteProductRequest(id);
      return stub().deleteProduct(request).getSuccess();
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public List<ProductView> list(Integer page, Integer pageSize, Boolean onlyAvailable) {
    try {
      ListProductsRequest request = productMapper.toListProductsRequest(page, pageSize, onlyAvailable);
      return productMapper.toProductViewList(stub().listProducts(request).getProductsList());
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }
}
