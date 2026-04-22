package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.ReleaseTrack;

@Repository
public interface ReleaseTrackRepo extends JpaRepository<ReleaseTrack, Long> {

	List<ReleaseTrack> findByReleaseTrackId(long releaseTrackId);

	List<ReleaseTrack> findByCompanyId(Integer integer);

}
