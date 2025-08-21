package com.nuclei.bff.ports;

import com.nuclei.bff.dto.ProductView;
import java.util.List;

public interface IProductService {
  ProductView create(ProductView in);
  ProductView get(String id);
  ProductView update(String id, ProductView in);
  boolean delete(String id);
  List<ProductView> list(Integer page, Integer pageSize, Boolean onlyAvailable);
}

