package com.pfe.carbontracker.dto;

public class UserDTO {

    private Long id;
    private String name;
    private String emailContact;
    private String role;
    private String address;
    private String phone;
    private String companyName;  // juste le nom, pas l'objet entier

    // Constructeur depuis l'entité User
    public UserDTO(com.pfe.carbontracker.model.User user) {
        this.id          = user.getId();
        this.name        = user.getName();
        this.emailContact = user.getEmailContact();
        this.role        = user.getRole();
        this.address     = user.getAddress();
        this.phone       = user.getPhone();
        this.companyName = (user.getCompany() != null) 
                           ? user.getCompany().getName() 
                           : null;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmailContact() { return emailContact; }
    public String getRole() { return role; }
    public String getAddress() { return address; }
    public String getPhone() { return phone; }
    public String getCompanyName() { return companyName; }
}