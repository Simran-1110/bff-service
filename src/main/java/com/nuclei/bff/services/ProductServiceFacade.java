package com.nuclei.bff.services;

import com.nuclei.bff.ports.IProductService;
import com.nuclei.bff.dto.ProductView;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceFacade {

  private final IProductService IProductService;

  @Retry(name = "grpc-default")
  public ProductView create(ProductView in) { return IProductService.create(in); }

  @Retry(name = "grpc-default")
  public ProductView get(String id) { return IProductService.get(id); }

  @Retry(name = "grpc-default")
  public ProductView update(String id, ProductView in) { return IProductService.update(id, in); }

  @Retry(name = "grpc-default")
  public boolean delete(String id) { return IProductService.delete(id); }

  @Retry(name = "grpc-default")
  public List<ProductView> list(Integer page, Integer size, Boolean onlyAvailable) {
    return IProductService.list(page, size, onlyAvailable);
  }
}
