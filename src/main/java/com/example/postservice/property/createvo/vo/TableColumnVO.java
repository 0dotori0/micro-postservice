package com.example.postservice.property.createvo.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "테이블 컬럼 정보")
public class TableColumnVO implements Serializable {

  /**
   * 컬럼명
   */
  @Schema(description = "컬럼명")
  private String columnName;

  /**
   * 데이터 타입
   */
  @Schema(description = "자료형 타입")
  private String dataType;

  /**
   * 컬럼 설명
   */
  @Schema(description = "설명")
  private String columnComment;
}
