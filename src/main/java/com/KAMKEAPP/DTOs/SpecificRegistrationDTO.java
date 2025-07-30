package com.KAMKEAPP.DTOs;

import com.KAMKEAPP.model.SpecificRegistrationMaster;

public class SpecificRegistrationDTO {
	 private Long id;
	    private String membershipType;
	    private String providerFor;  // New Field
	    private String typeOfProfession;  // New Field
	    
	    public SpecificRegistrationDTO(SpecificRegistrationMaster spRg) {
	        this.id = spRg.getId();
	        this.membershipType = spRg.getMembershipType();
	        this.providerFor = spRg.getProviderFor();
	        this.typeOfProfession = spRg.getTypeOfProfession().getTypeOfProfession();
	    }

		public Long getId() {
			return id;
		}

		public void setId(Long id) {
			this.id = id;
		}

		public String getMembershipType() {
			return membershipType;
		}

		public void setMembershipType(String membershipType) {
			this.membershipType = membershipType;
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
