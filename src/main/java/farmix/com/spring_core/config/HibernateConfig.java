package farmix.com.spring_core.config;

import lombok.extern.slf4j.Slf4j;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.hibernate.HibernateTransactionManager;
import org.springframework.orm.jpa.hibernate.LocalSessionFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Properties;

/**
 * Pure Hibernate configuration.
 *
 * - SessionFactory is the Hibernate equivalent of JPA's EntityManagerFactory.
 * - HibernateTransactionManager integrates @Transactional with Hibernate sessions.
 * - PostgreSQLDialect tells Hibernate to generate PostgreSQL-compatible DDL and SQL.
 */
@Slf4j
@Configuration
@EnableTransactionManagement          // enables @Transactional on service methods
public class HibernateConfig {

    // Overridable via application.properties so tests can swap to H2Dialect
    @Value("${hibernate.dialect:org.hibernate.dialect.PostgreSQLDialect}")
    private String hibernateDialect;

    @Value("${hibernate.hbm2ddl.auto:update}")
    private String ddlAuto;

    @Value("${hibernate.show_sql:false}")
    private String showSql;

    @Value("${hibernate.format_sql:true}")
    private String formatSql;

    /**
     * LocalSessionFactoryBean scans entity classes and builds the Hibernate SessionFactory.
     * DataSource is provided by Spring Boot's auto-configured connection pool (HikariCP).
     */
    @Bean
    public LocalSessionFactoryBean sessionFactory(DataSource dataSource) {
        log.info("Configuring Hibernate SessionFactory with dialect={}, ddl-auto={}", hibernateDialect, ddlAuto);

        LocalSessionFactoryBean factory = new LocalSessionFactoryBean();
        factory.setDataSource(dataSource);
        factory.setPackagesToScan("farmix.com.spring_core.model");   // scans all @Entity classes

        Properties props = new Properties();
        // Dialect — PostgreSQL in production, overridden to H2 in tests
        props.setProperty("hibernate.dialect",          hibernateDialect);
        // DDL management — 'update' keeps schema in sync; use 'validate' in strict prod
        props.setProperty("hibernate.hbm2ddl.auto",    ddlAuto);
        // SQL logging
        props.setProperty("hibernate.show_sql",         showSql);
        props.setProperty("hibernate.format_sql",       formatSql);
        // Connection handling — use ThreadLocalSessionContext for session-per-thread pattern
//        props.setProperty("hibernate.current_session_context_class", "org.springframework.orm.hibernate.SpringSessionContext");
        // Batching for better insert/update performance
        props.setProperty("hibernate.jdbc.batch_size",  "20");
        props.setProperty("hibernate.order_inserts",    "true");
        props.setProperty("hibernate.order_updates",    "true");

        factory.setHibernateProperties(props);


        return factory;
    }

    /**
     * HibernateTransactionManager binds @Transactional to Hibernate's Session lifecycle.
     * It opens/closes sessions and commits/rolls back transactions automatically.
     */
    @Bean
    public PlatformTransactionManager transactionManager(SessionFactory sessionFactory) {
        HibernateTransactionManager txManager = new HibernateTransactionManager(sessionFactory);
        log.info("Registered HibernateTransactionManager");
        return txManager;
    }
}