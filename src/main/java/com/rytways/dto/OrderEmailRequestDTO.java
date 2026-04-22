package com.rytways.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderEmailRequestDTO {

	private String html;
	
	private String to;
}
