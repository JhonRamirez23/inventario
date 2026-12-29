package com.sistema.inventario;

import static org.assertj.core.api.Assertions.assertThat;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class MigrationIT {

	@Autowired
	private Flyway flyway;

	@Test
	void flywayAppliesV1AndHibernateValidates() {
		assertThat(flyway.info().applied()).hasSize(2);
		assertThat(flyway.info().current()).isNotNull();
		assertThat(flyway.info().current().getVersion().getVersion()).isEqualTo("2");
	}
}
