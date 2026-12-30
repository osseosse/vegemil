package com.vegemil.controller;

import java.util.Collections;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.vegemil.domain.EsgDocumentDTO;
import com.vegemil.service.EsgDocumentService;

import lombok.RequiredArgsConstructor;

/** ESG 자료 관리 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/manage/esg")
public class AdminEsgController {

	private final EsgDocumentService esgDocumentService;

	/** 자료 목록 화면 */
	@GetMapping("/list")
	public String list(@ModelAttribute("params") EsgDocumentDTO params, Model model) {
		model.addAttribute("documents", esgDocumentService.getList(params));
		return "admin/esg/list";
	}

	/** 자료 등록 및 수정 화면 */
	@GetMapping("/form")
	public String form(@RequestParam(required = false) Long idx, Model model) {
		EsgDocumentDTO document = idx == null ? new EsgDocumentDTO() : esgDocumentService.get(idx);
		if (document == null) {
			return "redirect:/admin/manage/esg/list";
		}
		model.addAttribute("doc", document);
		return "admin/esg/form";
	}

	/** 등록, 수정, 노출 전환, 삭제 처리 */
	@PostMapping("/save")
	@ResponseBody
	public Map<String, Object> save(EsgDocumentDTO params,
			@RequestParam(required = false) MultipartFile uploadFile, Authentication authentication) {
		// 작업자는 로그인한 관리자 ID로 기록
		params.setModId(authentication.getName());
		return Collections.singletonMap("result", esgDocumentService.save(params, uploadFile));
	}
}
