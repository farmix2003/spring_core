package farmix.com.spring_core.service;

import farmix.com.spring_core.dao.TrainingTypeDAO;
import farmix.com.spring_core.model.TrainingType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.DefaultTransactionDefinition;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainingTypeService {

    private final TrainingTypeDAO trainingTypeDAO;
    private final PlatformTransactionManager transactionManager;

    /**
     * Seed default training types if table is empty.
     * Explicitly manages transaction using PlatformTransactionManager to ensure Hibernate session context is active.
     */
    @Transactional
    public void seedTrainingTypes() {
        DefaultTransactionDefinition def = new DefaultTransactionDefinition();
        def.setName("seedTrainingTypes");
        def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);

        TransactionStatus status = transactionManager.getTransaction(def);
        try {
            if (trainingTypeDAO.count() == 0) {
                trainingTypeDAO.save(TrainingType.builder().trainingTypeName("Yoga").build());
                trainingTypeDAO.save(TrainingType.builder().trainingTypeName("Zumba").build());
                trainingTypeDAO.save(TrainingType.builder().trainingTypeName("Strength").build());
                trainingTypeDAO.save(TrainingType.builder().trainingTypeName("Cardio").build());
                trainingTypeDAO.save(TrainingType.builder().trainingTypeName("Pilates").build());
                log.info("Seeded {} training types", trainingTypeDAO.count());
            }
            transactionManager.commit(status);
        } catch (Exception e) {
            transactionManager.rollback(status);
            throw e;
        }
    }
    @Transactional(readOnly = true)
    public long count() {
        return trainingTypeDAO.count();
    }
}

