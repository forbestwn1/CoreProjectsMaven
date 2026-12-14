package com.nosliw.tool.brush.design;

import com.nosliw.common.utils.HAPUtilityFile;
import com.nosliw.core.application.common.design.HAPSessionChange;
import com.nosliw.tool.brush.definition.element.ui.HAPStoryElementUIContentHtml;
import com.nosliw.tool.brush.design.change.HAPStoryChangeItemElementNew;

public class HAPStoryDesignUtilityUI {

	public static HAPStoryChangeItemElementNew newUIContentHtmlFromFile(HAPSessionChange changeSession1, String fileName, Class className) {
		HAPStorySessionChange changeSession = (HAPStorySessionChange)changeSession1;

		String content = HAPUtilityFile.readFile(className, fileName);
		HAPStoryElementUIContentHtml htmlContentElement = new HAPStoryElementUIContentHtml(content);
		return changeSession.addChangeItemNew(htmlContentElement);
	}
	
	public static HAPStoryChangeItemElementNew newUIContentHtml(HAPSessionChange changeSession1, String content) {
		HAPStorySessionChange changeSession = (HAPStorySessionChange)changeSession1;

		HAPStoryElementUIContentHtml htmlContentElement = new HAPStoryElementUIContentHtml(content);
		return changeSession.addChangeItemNew(htmlContentElement);
	}
	
}
