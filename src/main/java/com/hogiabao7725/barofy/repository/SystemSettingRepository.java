package com.hogiabao7725.barofy.repository;

import com.hogiabao7725.barofy.entity.SystemSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SystemSettingRepository extends JpaRepository<SystemSetting, String> {

    List<SystemSetting> findByGroupNameAndIsPublicTrue(String groupName);
}
