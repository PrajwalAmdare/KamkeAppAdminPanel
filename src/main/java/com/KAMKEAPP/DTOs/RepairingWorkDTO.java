package com.KAMKEAPP.DTOs;

import com.KAMKEAPP.model.RepairingWork;
import com.KAMKEAPP.model.WorkIsFor;

public class RepairingWorkDTO {
	private Long id;
    private String repairingWorkName;
    private String providerFor; 
    private String typeOfProfession;

    public RepairingWorkDTO(RepairingWork repairingwork) {
        this.id = repairingwork.getId();
        this.repairingWorkName = repairingwork.getRepairingWorkName();
        this.providerFor = repairingwork.getProviderFor();
        this.typeOfProfession = repairingwork.getTypeOfProfession().getTypeOfProfession();
    }

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getRepairingWorkName() {
		return repairingWorkName;
	}

	public void setRepairingWorkName(String repairingWorkName) {
		this.repairingWorkName = repairingWorkName;
	}

	public String getProviderFor() {
		return providerFor;
	}

	public void setProviderFor(String providerFor) {
		this.providerFor = providerFor;
	}

	public String getTypeOfProfession() {
		return typeOfProfession;
	}

	public void setTypeOfProfession(String typeOfProfession) {
		this.typeOfProfession = typeOfProfession;
	}


}
