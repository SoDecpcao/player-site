package com.example.loveplayer.repo;

import com.example.loveplayer.model.Track;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrackRepository extends JpaRepository<Track, Long> {}