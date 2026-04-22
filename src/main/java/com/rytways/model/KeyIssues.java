package com.rytways.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;

import lombok.Data;

@Data
@Entity

public class KeyIssues {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long keyIssuesId;
	private Long releaseTrackId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "releaseTrackId", nullable = true, insertable = false, updatable = false)
	private ReleaseTrack track;
	@Lob
	@Column(columnDefinition = "LONGTEXT")
	private String keyIssues;
	@Lob
	@Column(columnDefinition = "LONGTEXT")
	private String managementNotes;
	@Lob
	@Column(columnDefinition = "LONGTEXT")
	private String comment;

}
