package com.nuclei.bff.grpc;

import com.nuclei.bff.ports.IProductService;
import com.nuclei.bff.util.GrpcErrorMapper;
import com.nuclei.bff.dto.ProductView;
import com.nuclei.product.v1.messages.*;
import com.nuclei.product.v1.services.ProductServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ProductGrpcClient implements IProductService {

  private final ManagedChannel productChannel;

  private ProductServiceGrpc.ProductServiceBlockingStub stub() {
    return ProductServiceGrpc.newBlockingStub(productChannel);
  }

  @Override
  public ProductView create(ProductView in) {
    try {
      RequestProduct.Builder builder = RequestProduct.newBuilder()
          .setName(in.getName())
          .setPrice(Money.newBuilder().setAmount(in.getPrice()).setCurrency(in.getCurrency()).build())
          .setStockQuantity(in.getStockQuantity())
          .setStatus(ProductStatus.valueOf(in.getStatus()));
      
      if (in.getDescription() != null) {
        builder.setDescription(in.getDescription());
      }
      
      Product out = stub().createProduct(CreateProductRequest.newBuilder().setProduct(builder.build()).build()).getProduct();
      return ProductView.from(out);
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public ProductView get(String id) {
    try {
      return ProductView.from(stub().getProduct(GetProductRequest.newBuilder().setId(id).build()).getProduct());
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public ProductView update(String id, ProductView in) {
    try {
      UpdateProductRequest.Builder b = UpdateProductRequest.newBuilder().setId(id);
      if (in.getDescription()!=null) b.setDescription(in.getDescription());
      if (in.getPrice()!=null && in.getCurrency()!=null)
        b.setPrice(Money.newBuilder().setAmount(in.getPrice()).setCurrency(in.getCurrency()).build());
      if (in.getStockQuantity()!=null) b.setStockQuantity(in.getStockQuantity());
      if (in.getStatus()!=null) b.setStatus(ProductStatus.valueOf(in.getStatus()));
      if (in.getVersion()!=null) b.setExpectedVersion(in.getVersion());
      Product out = stub().updateProduct(b.build()).getProduct();
      return ProductView.from(out);
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public boolean delete(String id) {
    try {
      return stub().deleteProduct(DeleteProductRequest.newBuilder().setId(id).build()).getSuccess();
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }

  @Override
  public List<ProductView> list(Integer page, Integer pageSize, Boolean onlyAvailable) {
    try {
      ListProductsRequest.Builder b = ListProductsRequest.newBuilder();
      if (page!=null) b.setPage(page);
      if (pageSize!=null) b.setPageSize(pageSize);
      if (onlyAvailable != null) b.setOnlyAvailable(onlyAvailable);
      return stub().listProducts(b.build()).getProductsList().stream().map(ProductView::from).collect(Collectors.toList());
    } catch (StatusRuntimeException e) {
      throw GrpcErrorMapper.toHttp(e);
    }
  }
}
