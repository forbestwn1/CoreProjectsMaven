package com.nosliw.tool.brush.service;

import java.nio.file.Path;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.nosliw.common.serialization.HAPSerializationFormat;
import com.nosliw.common.serialization.HAPServiceParseEntity;
import com.nosliw.common.utils.HAPUtilityFileNio;
import com.nosliw.core.application.common.brick.HAPBundleForBrick;
import com.nosliw.core.application.common.brick.HAPIdBrick;
import com.nosliw.core.application.common.brick.serialize.HAPUtilityExport;
import com.nosliw.core.application.common.manual.HAPManualCompiler;
import com.nosliw.core.application.common.manual.HAPManualContentProviderText;
import com.nosliw.core.application.common.manual.HAPManualUtilityExporterContentProvider;
import com.nosliw.core.runtime.HAPRuntimeInfo;
import com.nosliw.tool.brush.converter.manual.HAPStoryConverterToManual;
import com.nosliw.tool.brush.design.HAPStoryDesign;
import com.nosliw.tool.brush.design.HAPStoryManagerDesign;

@Component
public class HAPStoryService{

	@Autowired
	private HAPStoryManagerDesign m_storyDesignMan;
	
	@Autowired
	private HAPServiceParseEntity m_parseService;

	@Autowired
	private HAPStoryManagerDesign m_designManager;

	@Autowired
	private HAPConfigureStoryPersistence m_storyConfigure;
	
	@Autowired
	private HAPManualCompiler m_manualCompiler;

	public HAPManualContentProviderText convertDesignToManual(HAPIdBrick brickId, HAPRuntimeInfo runtimeInfo) {
		HAPStoryDesign design = m_designManager.getDesign(brickId);
		//convert
		HAPManualContentProviderText contentProvider = HAPStoryConverterToManual.convert(design);
		//save bundle content
		Path manualFolder = HAPUtilityLocation.getManualFolder(this.m_storyDesignMan.getStoryStorageRootPath(), brickId);
		HAPManualUtilityExporterContentProvider.export(contentProvider, manualFolder);
		return contentProvider;
	}

	public HAPManualContentProviderText convertDesignToManual(HAPStoryDesign design, HAPRuntimeInfo runtimeInfo) {
		//convert
		HAPManualContentProviderText contentProvider = HAPStoryConverterToManual.convert(design);
		//save bundle content
		Path manualFolder = HAPUtilityLocation.getManualFolder(this.m_storyDesignMan.getStoryStorageRootPath(), design.getBrickId());
		HAPManualUtilityExporterContentProvider.export(contentProvider, manualFolder);
		return contentProvider;
	}

	public JSONObject getBundle(HAPIdBrick brickId, HAPRuntimeInfo runtimeInfo) {
		JSONObject out = null;
		
		Path rootPath = this.m_storyDesignMan.getStoryStorageRootPath();
		Path bundleFolder = HAPUtilityLocation.getBundleFolder(rootPath, brickId);
		
		out = HAPUtilityExport.importBundleToJsonObj(bundleFolder);
		
		if(out==null) {
			out = this.compileToBundle(brickId, runtimeInfo);
		}
		return out;
	}

	public JSONObject compileToBundle(HAPIdBrick brickId, HAPRuntimeInfo runtimeInfo) {
		Path manualFolder = HAPUtilityLocation.getManualFolder(this.getStoryStorageRootPath(), brickId);
		HAPManualContentProviderText contentProviderText = HAPManualUtilityExporterContentProvider.importContentText(manualFolder, m_parseService);
		
		HAPBundleForBrick bundleForBrick = m_manualCompiler.compileToBundle(contentProviderText, runtimeInfo);
		JSONObject out = new JSONObject(bundleForBrick.toStringValue(HAPSerializationFormat.JSON));

		Path rootPath = this.m_storyDesignMan.getStoryStorageRootPath();
		Path bundleFolder = HAPUtilityLocation.getBundleFolder(rootPath, brickId);
		HAPUtilityExport.exportBundle(out, bundleFolder);
		
		return out;
	}
	
	
	public Path getStoryStorageRootPath() {		return HAPUtilityFileNio.buildPath(this.m_storyConfigure.getPath());	}

}
