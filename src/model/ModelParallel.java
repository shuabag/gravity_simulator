package model;



import java.util.ArrayList;
import java.util.Set;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.Collectors;

public class ModelParallel extends Model{
    private final ForkJoinPool pool = new ForkJoinPool();
    @Override
    public void step() {
        pool.submit(()->this.p.parallelStream().forEach(p->p.interact(this))).join();
        pool.submit(()->this.p.parallelStream().forEach(Particle::move)).join();
        mergeParticles();
        updateGraphicalRepresentation();
    }

}