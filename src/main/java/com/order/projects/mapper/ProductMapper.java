package com.order.projects.mapper;

import com.order.projects.dto.request.ProductCreateRequest;
import com.order.projects.dto.request.ProductUpdateRequest;
import com.order.projects.dto.response.ProductResponse;
import com.order.projects.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    Product toEntity(ProductCreateRequest request);

    ProductResponse toResponse(Product product);

    void update(ProductUpdateRequest request,
                @MappingTarget Product product);

    List<ProductResponse> toResponse(List<Product> products);
}
