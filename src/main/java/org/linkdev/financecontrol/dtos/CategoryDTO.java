package org.linkdev.financecontrol.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CategoryDTO {
    Long id;
    String name;
    @Schema(hidden = true)
    Long userId;
}
