package com.example.main.entity;

import java.util.List;

<<<<<<< HEAD

import java.util.Set;
import java.lang.String;


=======
import java.util.Set;
import java.lang.String;

>>>>>>> a214df6d8478bc95cc72bb2c57ddf74f7ec8da85
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Team {
	@Id
	private String teamName;
<<<<<<< HEAD


    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "team")
//    @JsonManagedReference
    @JsonManagedReference(value = "team-employees")
    private List<Employee> employee;
    	
    

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "team")
    @JsonManagedReference(value = "team-sessions")

    private List<Sessions> sessions;

    
    @ManyToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private Set<Course> course;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "team")
    @JsonManagedReference
    private List<Task> task;


	private String teamLeadId;
	private String meetingLink;

	
	
}


=======

	private String teamLeadId;
	private String meetingLink;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "team")
	@JsonManagedReference
	private List<Employee> employee;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "team")
	private List<Sessions> sessions;

	@ManyToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
	private Set<Course> course;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "team")
	private List<Task> task;
}

>>>>>>> a214df6d8478bc95cc72bb2c57ddf74f7ec8da85
