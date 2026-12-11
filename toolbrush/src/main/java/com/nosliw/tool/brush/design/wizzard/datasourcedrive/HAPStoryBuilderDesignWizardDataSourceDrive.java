package com.nosliw.tool.brush.design.wizzard.datasourcedrive;

import org.springframework.stereotype.Component;

import com.nosliw.common.serialization.HAPServiceParseEntity;
import com.nosliw.common.utils.HAPConstantShared;
import com.nosliw.core.application.entity.datasource.HAPServiceDataSource;
import com.nosliw.core.application.entity.uitag.HAPServiceUITag;
import com.nosliw.core.configure.global.HAPConfigureMiniApp;
import com.nosliw.core.data.HAPDataTypeHelper;
import com.nosliw.core.data.HAPDataTypeManager;
import com.nosliw.tool.brush.design.wizzard.HAPStoryBuilderDesignWizard;
import com.nosliw.tool.brush.service.HAPStoryService;

@Component
public class HAPStoryBuilderDesignWizardDataSourceDrive extends HAPStoryBuilderDesignWizard{

	public HAPStoryBuilderDesignWizardDataSourceDrive(HAPServiceParseEntity entityParseService, HAPDataTypeHelper dataTypeHelper, HAPDataTypeManager dataTypeMan, HAPServiceUITag uiTagService, HAPServiceDataSource dataSourceService, HAPStoryService storyService, HAPConfigureMiniApp miniAppConfigure) {
		super(HAPConstantShared.STORY_BUILDER_DATASOURCEDRIVE, new HAPStoryWizzardDefinitionDataSourceDrive(entityParseService, dataTypeHelper, dataTypeMan, uiTagService, dataSourceService, storyService, miniAppConfigure), entityParseService);
	}

}
