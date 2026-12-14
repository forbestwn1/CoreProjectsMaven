package com.nosliw.core.application.common.design;

import com.nosliw.common.serialization.HAPParserEntityImpWithDomain;

public abstract class HAPStoryParserEntityMetadataStep extends HAPParserEntityImpWithDomain{

	@Override
	public String getDomain() {    return HAPMetadataStep.PARSABLEENTITYDOMAIN;   }

}
