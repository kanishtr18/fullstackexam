package com.example.demo.service;

import com.example.demo.dto.FolderRequestDTO;
import com.example.demo.entity.Folder;
import com.example.demo.entity.User;
import com.example.demo.repository.FolderRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class FolderService {

	@Autowired
	private FolderRepository folderRepository;

	@Autowired
	private UserRepository userRepository;

	public Folder createFolder(FolderRequestDTO request) {
		User owner = userRepository.findById(request.getOwnerId())
				.orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Folder owner not found"));

		Folder folder = new Folder();
		folder.setFoldername(request.getFoldername());
		folder.setOwner(owner);
		folder.setCreatedAt(LocalDateTime.now());
		folder.setUpdatedAt(LocalDateTime.now());
		return folderRepository.save(folder);
	}

	public List<Folder> listFoldersForUser(Long ownerId) {
		userRepository.findById(ownerId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));
		return folderRepository.findByOwnerId(ownerId);
	}
}
