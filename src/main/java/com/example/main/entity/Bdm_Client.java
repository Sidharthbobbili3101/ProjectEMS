package com.example.main.entity;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.CascadeType;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Bdm_Client {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int companyId;
	private String companyPassword;
	private String companyName;
	private String companyStrength;
	private String companyRole;
	private String referencePerson;
	private String companyLink;
	private String experience;
	private String jobDescription;
	private Long contactNumber;
	private String referencePersonEmail;
	private String location;
	
	@ElementCollection
	private List<String> employee;

	@ManyToMany(mappedBy = "bdmClients", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
	@JsonBackReference
	private Set<Employee> employees = new HashSet<>();

	@Override
	public int hashCode() {
		// Use only companyId for hashCode, avoiding cyclic references
		return companyId;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null || getClass() != obj.getClass())
			return false;
		Bdm_Client other = (Bdm_Client) obj;
		return companyId == other.companyId;
	}
}