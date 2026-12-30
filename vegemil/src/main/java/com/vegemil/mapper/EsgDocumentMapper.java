package com.vegemil.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.vegemil.domain.EsgDocumentDTO;

@Mapper
public interface EsgDocumentMapper {

	List<EsgDocumentDTO> selectEsgDocumentList(EsgDocumentDTO params);

	EsgDocumentDTO selectEsgDocument(Long idx);

	int insertEsgDocument(EsgDocumentDTO params);

	int updateEsgDocument(EsgDocumentDTO params);
}
