package com.vegemil.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.vegemil.domain.EsgDocumentDTO;
import com.vegemil.mapper.EsgDocumentMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EsgDocumentService {

	private final EsgDocumentMapper esgDocumentMapper;
	private final ImageServerService imageServerService;

	/** 검색 조건에 맞는 자료 목록 조회 */
	public List<EsgDocumentDTO> getList(EsgDocumentDTO params) {
		return esgDocumentMapper.selectEsgDocumentList(params);
	}

	/** 공개 중인 자료 목록 조회 */
	public List<EsgDocumentDTO> getPublicList() {
		EsgDocumentDTO params = new EsgDocumentDTO();
		params.setUseYn("Y");
		return getList(params);
	}

	/** 자료 단건 조회 */
	public EsgDocumentDTO get(Long idx) {
		return esgDocumentMapper.selectEsgDocument(idx);
	}

	/** 자료 등록 및 수정. idx가 없으면 등록함 */
	public boolean save(EsgDocumentDTO params, MultipartFile uploadFile) {
		// 새 파일이 있을 때만 업로드하고 없으면 기존 파일 유지
		if (uploadFile != null && !uploadFile.isEmpty()) {
			String fileName = uploadFile.getOriginalFilename();
			if (!"pdf".equalsIgnoreCase(StringUtils.getFilenameExtension(fileName))) {
				throw new IllegalArgumentException("PDF 파일만 등록 가능");
			}
			params.setFileUrl(imageServerService.upload(uploadFile, "esg"));
			params.setFileName(fileName);
		}

		int result = params.getIdx() == null
				? esgDocumentMapper.insertEsgDocument(params)
				: esgDocumentMapper.updateEsgDocument(params);
		return result == 1;
	}
}
