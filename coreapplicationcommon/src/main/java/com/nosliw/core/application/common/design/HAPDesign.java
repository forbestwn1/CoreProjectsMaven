package com.nosliw.core.application.common.design;

import com.nosliw.common.constant.HAPAttribute;
import com.nosliw.common.constant.HAPEntityWithAttribute;
import com.nosliw.common.info.HAPEntityInfoImp;

@HAPEntityWithAttribute
public class HAPDesign extends HAPEntityInfoImp{

	@HAPAttribute
	public static final String IDINDEX = "idIndex";

	@HAPAttribute
	public static final String OWNER = "owner";
	
	@HAPAttribute
	public static final String BUILDERID = "builderId";
	
	@HAPAttribute
	public static final String ROOTBRICKTYPE = "rootBrickType";
	
	@HAPAttribute
	public static final String STORY = "story";
	
	@HAPAttribute
	public static final String INITSTEP = "initStep";
	
	@HAPAttribute
	public static final String STEP = "step";
	

	
	
}
