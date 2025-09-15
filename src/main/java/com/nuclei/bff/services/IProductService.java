package com.nuclei.bff.services;

import com.nuclei.bff.dto.ProductDto;

import java.util.List;

public interface IProductService {
  ProductDto create(ProductDto in);
  ProductDto get(String id);
  ProductDto update(String id, ProductDto in);
  boolean delete(String id);
  List<ProductDto> list(Integer page, Integer pageSize, Boolean onlyAvailable);
  List<ProductDto> list(Integer page, Integer pageSize, Boolean onlyAvailable, Double minPrice, Double maxPrice, String currency);
}

