package com.vegemil.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.vegemil.domain.AdminAdEctDTO;
import com.vegemil.domain.AdminAviCFDTO;
import com.vegemil.domain.AdminRadioCMDTO;
import com.vegemil.domain.AdminVideoContestDTO;
import com.vegemil.domain.AgencyDTO;
import com.vegemil.domain.EsgDocumentDTO;
import com.vegemil.domain.MediaNewsDTO;
import com.vegemil.domain.SearchDTO;
import com.vegemil.service.AdminAdEtcService;
import com.vegemil.service.AdminAviCFService;
import com.vegemil.service.AdminAviRadioCMService;
import com.vegemil.service.AdminPrintADService;
import com.vegemil.service.AdminVideoContestService;
import com.vegemil.service.CompanyService;
import com.vegemil.service.EsgDocumentService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class CompanyController {

	@Autowired
    private final CompanyService companyService;

	private final EsgDocumentService esgDocumentService;
	
	@Autowired
	private AdminAviCFService adminAviCFService;
	
	@Autowired
	private AdminAviRadioCMService adminRadioCMSerive;
	
	@Autowired 
	private AdminVideoContestService adminVideoContestService;
	
	@Autowired
	private AdminAdEtcService adminAdEtcService;
	
	@Autowired
	private AdminPrintADService adminPrintADService;

	@RequestMapping(value = "/company/{viewName}")
    public String moveCompany(@PathVariable(value = "viewName", required = false) String viewName, Model model, 
    											@CookieValue(value = "lang", required = false) String localCookie)throws Exception{
	
		if("en".equals(localCookie)) {
			return "en/" + viewName;
		}
		if("vi-VN".equals(localCookie)) {
			return "vn/" + viewName;
		}

		if(viewName.equals("media")) {
			AdminAviCFDTO cfDto = new AdminAviCFDTO(); cfDto.setTOnair("1");
			AdminAdEctDTO etcDto = new AdminAdEctDTO(); etcDto.setTOnair("1"); 
			
			List<AdminAviCFDTO> cfList = adminAviCFService.getAdminAviCFList(cfDto);
			List<AdminRadioCMDTO> cmList = adminRadioCMSerive.getRadioCMList(null);
			//List<AdminVideoContestDTO> contestList = adminVideoContestService.getAdminVideoContestList(null);
			List<AdminAdEctDTO> etcList =  adminAdEtcService.getAdminAdEtcList(etcDto);
			
			model.addAttribute("cfList", cfList);
			model.addAttribute("cmList", cmList);
			
			model.addAttribute("etcList", etcList);
			model.addAttribute("printList", adminPrintADService.getPrintADListForDisplay());
			
			model.addAttribute("cfLoadId" ,cfList.get(0).getTYoutube().replace("https://www.youtube.com/embed/", ""));
			model.addAttribute("cmLoadId" ,cmList.get(0).getTYoutube().replace("https://www.youtube.com/embed/", ""));		
			model.addAttribute("etcLoadId",etcList.get(0).getTFlv().replace("https://www.youtube.com/embed/", ""));
		}
		return "company/"+viewName;
    }
	
	@GetMapping("/company/agency") public String getAgencyInfo(Model model, AgencyDTO params){
		return "company/agency"; 
	}
	
	@RequestMapping(value = "/company/agencyDev")
    public @ResponseBody List<AgencyDTO> getAgencyListByArea(@ModelAttribute("params") final AgencyDTO params, HttpServletRequest req, 
    			Map<String, Object> commandMap)throws Exception{
		
		List<AgencyDTO> agencyList = companyService.getAgencyList(params);
		return agencyList;
    }
	
	@RequestMapping(value = "/company/agencyDevSearch")
	public @ResponseBody List<AgencyDTO> getAgencyListBykeyword(@RequestParam("searchKeyword") String searchKeyword, 
						@RequestParam("searchType") String searchType, HttpServletRequest req, Map<String, Object> commandMap)throws Exception{
		
		AgencyDTO params = new AgencyDTO();
		params.setSearchKeyword(searchKeyword);
		params.setSearchType(searchType);
		List<AgencyDTO> agencyList = companyService.getAgencyList(params);
		return agencyList;
	}
	
    @GetMapping("/company/mediaNews")
    public String openFaqList(@ModelAttribute("params") final SearchDTO params, Model model) {
    	
    	List<MediaNewsDTO> mediaNewsList = companyService.findAllMediaNews(params);
        model.addAttribute("mediaNewsList", mediaNewsList);
        model.addAttribute("newsCount", params.getPaginationInfo().getTotalRecordCount());
        return "company/mediaNews";
    }
    
    @ResponseBody
    @GetMapping(value="/company/saveMediaNews")
	public boolean saveMediaNews(MediaNewsDTO params) throws Exception{
		boolean result = companyService.saveMediaNews(params);
		return result;
	}
    
    @GetMapping("/company/notice")
    public String openNotice(Model model) {
        return "company/notice";
    }

    /** ESG 정보 공개 */
    @GetMapping("/company/esg_disclosure")
    public String openEsgDisclosure(Model model) {
        model.addAttribute("documents", esgDocumentService.getPublicList());
        return "company/esg_disclosure";
    }

    /** ESG 자료 PDF 미리보기 */
    @GetMapping("/company/esg_disclosure/{idx}")
    public String openEsgPreview(@PathVariable("idx") Long idx, Model model) {
        EsgDocumentDTO document = esgDocumentService.get(idx);
        // 삭제되거나 숨긴 자료는 목록으로 이동
        if (document == null || !"Y".equals(document.getUseYn())) {
            return "redirect:/company/esg_disclosure";
        }
        model.addAttribute("doc", document);
        return "company/esg_preview";
    }


}
