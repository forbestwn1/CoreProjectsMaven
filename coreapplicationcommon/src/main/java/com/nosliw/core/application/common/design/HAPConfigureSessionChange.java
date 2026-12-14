package com.nosliw.core.application.common.design;

public class HAPConfigureSessionChange {

	private Boolean m_extend;
	
	public HAPConfigureSessionChange() {
		this(null);
	}
	
    public HAPConfigureSessionChange(Boolean extend) {
		this.m_extend = extend;
		if(this.m_extend==null) {
			this.m_extend = true;
		}
    	
    }
	
	public boolean isExtend() {   return this.m_extend;    }
	public void notExtend() {   this.m_extend = false;    }

}
