package com.example.postservice.property.createvo.vo;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateFileVO implements Serializable {

  private String fileName;

  private String packagePath;

  private String user;

  private String description;
}
