package com.nuclei.bff.dto;

import lombok.*;

@Data @AllArgsConstructor @NoArgsConstructor
public class Pagination {
  private int page = 1;
  private int pageSize = 20;
}
