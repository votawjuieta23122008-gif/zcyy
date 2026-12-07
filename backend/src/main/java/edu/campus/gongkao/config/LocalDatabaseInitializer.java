package edu.campus.gongkao.config;

import edu.campus.gongkao.dto.RegisterRequest;
import edu.campus.gongkao.service.AuthService;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("local & !prod")
public class LocalDatabaseInitializer implements ApplicationRunner {
    private static final String DEMO_USER_EMAIL = "demo-user@example.test";

    private final DataSource dataSource;
    private final JdbcTemplate jdbc;
    private final AuthService authService;
    private final PasswordEncoder passwordEncoder;
    private final String userPassword;
    private final String adminPassword;

    public LocalDatabaseInitializer(
            DataSource dataSource,
            JdbcTemplate jdbc,
            AuthService authService,
            PasswordEncoder passwordEncoder,
            @Value("${app.demo.user-password:}") String userPassword,
            @Value("${app.demo.admin-password:}") String adminPassword) {
        this.dataSource = dataSource;
        this.jdbc = jdbc;
        this.authService = authService;
        this.passwordEncoder = passwordEncoder;
        this.userPassword = userPassword;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        var schema = new ResourceDatabasePopulator(
                new ClassPathResource("db/schema.sql"),
                new ClassPathResource("db/migration-20261118-two-roles.sql"),
                new ClassPathResource("db/migration-20261118-password-reset.sql"));
        schema.setSqlScriptEncoding("UTF-8");
        schema.execute(dataSource);

        if (!userPassword.isBlank() && !accountExists(DEMO_USER_EMAIL)) {
            authService.register(new RegisterRequest(DEMO_USER_EMAIL, userPassword, "演示用户"));
        }
        if (!adminPassword.isBlank() && !accountExists("admin")) {
            jdbc.update(
                    "INSERT INTO sys_user (email, password_hash, display_name, role) "
                            + "VALUES (?, ?, ?, 'ADMIN') ON DUPLICATE KEY UPDATE id=id",
                    "admin", passwordEncoder.encode(adminPassword), "演示管理员");
        }

        var seed = new ResourceDatabasePopulator(new ClassPathResource("db/seed.sql"));
        seed.setSqlScriptEncoding("UTF-8");
        seed.execute(dataSource);
    }

    private boolean accountExists(String email) {
        return Boolean.TRUE.equals(jdbc.queryForObject(
                "SELECT EXISTS(SELECT 1 FROM sys_user WHERE email=?)", Boolean.class, email));
    }
}
