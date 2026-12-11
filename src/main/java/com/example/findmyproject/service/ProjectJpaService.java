/*
 * You can use the following import statements
 *
 * import org.springframework.beans.factory.annotation.Autowired;
 * import org.springframework.http.HttpStatus;
 * import org.springframework.stereotype.Service;
 * import org.springframework.web.server.ResponseStatusException;
 * 
 * import java.util.*;
 *
 */

// Write your code here
package com.example.findmyproject.service;

import com.example.findmyproject.model.*;
import com.example.findmyproject.repository.ProjectRepository;
import com.example.findmyproject.repository.ProjectJpaRepository;
import com.example.findmyproject.repository.ResearcherJpaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service
public class ProjectJpaService implements ProjectRepository {

    @Autowired
    private ProjectJpaRepository projectJpaRepository;

    @Autowired
    private ResearcherJpaRepository researcherJpaRepository;

    @Override
    public List<Project> getProjects() {
        return projectJpaRepository.findAll();
    }

    @Override
    public Project getProjectById(int projectId) {
        try {
            return projectJpaRepository.findById(projectId).get();
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    @Override
    public Project addProject(Project project) {
        List<Integer> researchersId = new ArrayList<>();
        // get complete researchers id as a list
        if (project.getResearchers() != null) {
            for (Researcher researcher : project.getResearchers()) {
                researchersId.add(researcher.getResearcherId());
            }
        }
        // now using the findAllById jpaRespository method collect all the reseachers
        // using the collected researcher's Id
        List<Researcher> researchers = researcherJpaRepository.findAllById(researchersId);
        // now check the length to confirm that the both receive researcher's id length
        // and collected researchers length are same or not
        if (researchers.size() != researchersId.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        // SET the collected researchers to the current project
        project.setResearchers(researchers);
        // now save the project
        Project savedProject = projectJpaRepository.save(project);
        // now add the current project to the collected researchers one by one
        for (Researcher researcher : researchers) {
            researcher.getProjects().add(savedProject);
        }
        // save the researchers which are edited
        researcherJpaRepository.saveAll(researchers);
        // return the added project
        return savedProject;
    }

    @Override
    public Project updateProject(int projectId, Project project) {
        try {
            Project newProject = projectJpaRepository.findById(projectId).get();

            if (project.getProjectName() != null) {
                newProject.setProjectName(project.getProjectName());
            }
            if (project.getBudget() != 0) {
                newProject.setBudget(project.getBudget());
            }
            if (project.getResearchers() != null) {
                List<Integer> researchersId = new ArrayList<>();

                for (Researcher researcher : project.getResearchers()) {
                    researchersId.add(researcher.getResearcherId());
                }
                // new Researchers
                List<Researcher> newResearchers = researcherJpaRepository.findAllById(researchersId);
                // checking the length
                if (newResearchers.size() != researchersId.size()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
                }
                // now going to collect the old researchers from the existing(newProject)
                // project
                List<Researcher> oldResearchers = newProject.getResearchers();

                // remove the updating project from the oldResearchers
                for (Researcher researcher : oldResearchers) {
                    researcher.getProjects().remove(newProject);
                }
                // save
                researcherJpaRepository.saveAll(oldResearchers);
                // add the updating project to the new researchers

                for (Researcher researcher : newResearchers) {
                    researcher.getProjects().add(newProject);
                }
                researcherJpaRepository.saveAll(newResearchers);
                newProject.setResearchers(newResearchers);

            }
            projectJpaRepository.save(newProject);
            return newProject;
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    @Override

    public void deleteProject(int projectId) {
        try {
            Project projectToDelete = projectJpaRepository.findById(projectId).get();
            List<Researcher> researchers = projectToDelete.getResearchers();
            // going to remove the project from the researchers
            for (Researcher researcher : researchers) {
                researcher.getProjects().remove(projectToDelete);
            }
            researcherJpaRepository.saveAll(researchers);

            projectJpaRepository.deleteById(projectId);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        throw new ResponseStatusException(HttpStatus.NO_CONTENT);
    }

    @Override
    public List<Researcher> getProjectResearchers(int projectId) {
        try {
            Project project = projectJpaRepository.findById(projectId).get();
            return project.getResearchers();
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
}