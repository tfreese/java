package de.freese.dependency.update.coordinate;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author Thomas Freese
 * @since 28.05.23
 */
public final class CoordinateResolver implements Supplier<List<Coordinate>> {
    private static final Logger LOGGER = LoggerFactory.getLogger(CoordinateResolver.class);

    private final List<CoordinateSupplier> coordinateSuppliers = new ArrayList<>();

    private Predicate<Coordinate> coordinateFilter = coord -> true;

    public CoordinateResolver add(final CoordinateSupplier coordinateSupplier) {
        this.coordinateSuppliers.add(Objects.requireNonNull(coordinateSupplier, "coordinateSupplier required"));

        return this;
    }

    /**
     * Default: {@code Paths.get(System.getProperty("user.home"), ".gradle", "gradle.properties")}
     **/
    public CoordinateResolver fromGradleProperties() {
        return fromGradleProperties(Path.of(System.getProperty("user.home"), ".gradle", "gradle.properties"));
    }

    public CoordinateResolver fromGradleProperties(final Path path) {
        add(CoordinateSupplier.fromGradleProperties(Objects.requireNonNull(path, "path required")));

        return this;
    }

    public CoordinateResolver fromGradleVersionCatalog(final Path path) {
        add(CoordinateSupplier.fromGradleVersionCatalog(Objects.requireNonNull(path, "path required")));

        return this;
    }

    public CoordinateResolver fromIvy(final Path path) {
        add(CoordinateSupplier.fromIvy(Objects.requireNonNull(path, "path required")));

        return this;
    }

    public CoordinateResolver fromMavenPom(final Path path) {
        add(CoordinateSupplier.fromMavenPom(Objects.requireNonNull(path, "path required")));

        return this;
    }

    @Override
    public List<Coordinate> get() {
        final List<Coordinate> coordinates = new ArrayList<>(256);

        for (final CoordinateSupplier coordinateSupplier : coordinateSuppliers) {
            coordinateSupplier.get().stream()
                    .filter(coordinateFilter)
                    .forEach(coordinates::add);
        }

        LOGGER.info("Coordinates resolved: {}", coordinates.size());

        return coordinates;
    }

    public CoordinateResolver setFilter(final Predicate<Coordinate> coordinateFilter) {
        this.coordinateFilter = Objects.requireNonNull(coordinateFilter, "coordinateFilter required");

        return this;
    }
}
