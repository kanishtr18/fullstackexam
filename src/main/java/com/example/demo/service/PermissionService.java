package com.example.demo.service;

import com.example.demo.entity.File;
import com.example.demo.entity.Permission;
import com.example.demo.entity.User;
import com.example.demo.repository.FileRepository;
import com.example.demo.repository.PermissionRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.*;

@Service
public class PermissionService {

	@Autowired
	private PermissionRepository permissionRepository;

	@Autowired
	private FileRepository fileRepository;

	@Autowired
	private UserRepository userRepository;

	public Permission grantPermission(Long fileId, Long userId, String type) {
		File file = fileRepository.findById(fileId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "File not found"));
		User user = userRepository.findById(userId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));

		Permission permission = new Permission();
		permission.setFile(file);
		permission.setUser(user);
		permission.setType(type == null ? "VIEW" : type.toUpperCase());
		Permission saved = permissionRepository.save(permission);

		file.getPermissions().add(saved);
		file.setShared(file.getPermissions().size() > 0);
		file.setSharedCount(file.getPermissions().size());
		fileRepository.save(file);

		return saved;
	}

	public void revokePermission(Long permissionId) {
		Permission p = permissionRepository.findById(permissionId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Permission not found"));
		File file = p.getFile();
		permissionRepository.delete(p);
		if (file != null) {
			int count = Math.max(0, file.getPermissions().size() - 1);
			file.setShared(count > 0);
			file.setSharedCount(count);
			fileRepository.save(file);
		}
	}

	public List<Permission> listPermissionsForFile(Long fileId) {
		File file = fileRepository.findById(fileId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "File not found"));
		return file.getPermissions();
	}
}

