package farmix.com.spring_core.model;

import java.time.LocalDate;

public class Trainee extends User{

    private long id;
    private String address;
    private LocalDate dateOfBirth;

    public Trainee() {
    }

    public Trainee(long id, String address, LocalDate dateOfBirth) {
        this.id = id;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
    }

    public Trainee(Long id, String firstName, String lastName, String username, String password, boolean isActive, long id1, String address, LocalDate dateOfBirth) {
        super(id, firstName, lastName, username, password, isActive);
        this.id = id1;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    @Override
    public Long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "Trainee{" +
                "id=" + id +
                ", address='" + address + '\'' +
                ", dateOfBirth=" + dateOfBirth +
                '}';
    }
}
