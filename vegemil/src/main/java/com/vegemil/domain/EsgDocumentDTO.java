package com.vegemil.domain;

import org.springframework.web.util.UriComponentsBuilder;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/** ESG 공개 자료 */
@Getter
@Setter
@ToString
public class EsgDocumentDTO {

	private static final String UPLOAD_PATH = "/images/vegemil-upload/esg/";

	private Long idx;
	/** E: 환경경영, S: 사회적 가치, G: 지배구조 */
	private String domain;
	/** 성과, 인증, 정책 */
	private String category;
	private String title;
	private String fileUrl;
	private String fileName;
	private String regDate;
	private Integer sortOrder;
	private String useYn;
	private String deleteYn;
	private String regId;
	private String modId;
	private String updatedAt;

	/** 원본 파일명으로 내려받는 주소. 이미지 API에 없는 기존 파일은 원래 주소 그대로 반환 */
	public String getDownloadUrl() {
		if (fileUrl == null || !fileUrl.contains(UPLOAD_PATH)) {
			return fileUrl;
		}
		return UriComponentsBuilder.fromHttpUrl(fileUrl)
				.replacePath("/api/download")
				.queryParam("folder", "esg")
				.queryParam("filename", fileUrl.substring(fileUrl.lastIndexOf('/') + 1))
				.queryParam("original_name", "{fileName}")
				.encode()
				.buildAndExpand(fileName)
				.toUriString();
	}
}
