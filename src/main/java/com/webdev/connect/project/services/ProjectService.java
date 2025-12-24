package com.webdev.connect.project.services;

import com.webdev.connect.project.entity.Project;
import com.webdev.connect.project.repository.ProjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    // CREATE
    public Project createProject(Project project) {
        return projectRepository.save(project);
    }

    // READ
    public Project getProjectById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Project not found"));
    }

    public List<Project> getProjectsByUser(Long userId) {
        return projectRepository.findByOwnerId(userId);
    }

    // UPDATE
    public Project updateProject(Long id, Project updatedProject) {
        Project existing = getProjectById(id);
        existing.setName(updatedProject.getName());
        existing.setDescription(updatedProject.getDescription());
        existing.setStartDate(updatedProject.getStartDate());
        existing.setEndDate(updatedProject.getEndDate());
        return projectRepository.save(existing);
    }

    // DELETE
    public void deleteProject(Long id) {
        projectRepository.deleteById(id);
    }
}
