package com.example.ott.repository;

import com.example.ott.entity.Channel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChannelRepository extends JpaRepository<Channel, Long> {

    List<Channel> findByIsActiveTrue();

    Page<Channel> findByIsActiveTrue(Pageable pageable);

    List<Channel> findByIsActiveTrueOrderByIdAsc();
}
