package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.ActivityMaster;
import com.rytways.model.IssueSolution;

@Repository
public interface IssueSolutionRepo extends JpaRepository<IssueSolution, Long>, JpaSpecificationExecutor<IssueSolution> {

	IssueSolution findByIssueTypeAndFunctionActivityId(String issueType, Long functionActivityId);

	IssueSolution findByIssueTypeAndFunctionActivityIdAndReleaseTrackId(String issueType, Long functionActivityId,
			Long releaseTrackId);

	List<ActivityMaster> findByReleaseTrackIdIsNotNull();

}
