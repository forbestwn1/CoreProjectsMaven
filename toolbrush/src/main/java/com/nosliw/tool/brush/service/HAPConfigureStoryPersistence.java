package com.nosliw.tool.brush.service;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix="application.nosliw-brush.persistence")
public class HAPConfigureStoryPersistence {

	private String path;
	
	public String getPath() {		return this.path;	}
	
	public void setPath(String path) {		this.path= path;	}
	
}
