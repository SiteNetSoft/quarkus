package io.quarkus.devui.arch;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.sql.DataSource;

import org.jboss.jandex.Index;
import org.junit.jupiter.api.Test;

import io.quarkus.devui.deployment.arch.ArchitectureModel;
import io.quarkus.devui.deployment.arch.ArchitectureModel.Edge;
import io.quarkus.devui.deployment.arch.ArchitectureModel.Node;
import io.quarkus.devui.deployment.arch.ArchitectureScanner;
import io.quarkus.devui.deployment.arch.ArchitectureScanner.Injection;

class ArchitectureScannerTest {

    @Test
    void keepsDatabaseDependencyWhenScanningEntityRelations() throws IOException {
        String store = ParcelStore.class.getName();
        Injection injection = new Injection(store, DataSource.class.getName(), null, Map.of());
        ArchitectureScanner scanner = new ArchitectureScanner(Index.of(ParcelStore.class), name -> true,
                List.of(store), List.of(injection), key -> Optional.empty(), List.of(), List.of());

        ArchitectureModel model = scanner.scan("parcels", "1.0", "4.0.2");

        assertThat(model.nodes()).filteredOn(Node::isExternal).extracting(Node::id).containsExactly("db:<default>");
        assertThat(model.edges()).contains(new Edge(store, "db:<default>", "queries", "DataSource"));
    }

    static class ParcelStore {
    }
}
