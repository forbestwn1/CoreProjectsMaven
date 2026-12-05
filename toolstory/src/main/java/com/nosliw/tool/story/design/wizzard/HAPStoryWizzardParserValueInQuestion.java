package com.nosliw.tool.story.design.wizzard;

import com.nosliw.common.serialization.HAPParserEntityImpWithDomain;

public abstract class HAPStoryWizzardParserValueInQuestion  extends HAPParserEntityImpWithDomain{

	@Override
	public String getDomain() {   return HAPStoryWizzardValueInQuestionair.PARSER_DOMAIN;  }
	
}
