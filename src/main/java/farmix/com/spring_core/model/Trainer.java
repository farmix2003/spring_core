package farmix.com.spring_core.model;

public class Trainer extends User{

    private Long id;
    private String specialization;

    public Trainer() {
    }

    public Trainer(Long id, String specialization) {
        this.id = id;
        this.specialization = specialization;
    }

    public Trainer(Long id, String firstName, String lastName, String username, String password, boolean isActive, Long id1, String specialization) {
        super(id, firstName, lastName, username, password, isActive);
        this.id = id1;
        this.specialization = specialization;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }
}
