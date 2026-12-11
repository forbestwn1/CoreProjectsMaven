package com.nosliw.tool.story.design;

import com.nosliw.common.serialization.HAPParserEntityImpWithDomain;

public abstract class HAPStoryParserEntityMetadataStep extends HAPParserEntityImpWithDomain{

	@Override
	public String getDomain() {    return HAPStoryDesignMetadataStep.PARSABLEENTITYDOMAIN;   }

}
