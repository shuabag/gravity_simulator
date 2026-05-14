package tests.java;

import model.Model;
import model.ModelParallel;
import model.Particle;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
public class ModelParallelTests {
    private static Model[] buildPair(List<Particle> ps){
       Model m = new Model();
       ModelParallel mp = new ModelParallel();
       for (Particle p : ps){
           m.p.add(new Particle(p.mass, p.speedX, p.speedY, p.x, p.y));
           mp.p.add(new Particle(p.mass, p.speedX, p.speedY, p.x, p.y));
       }
       return new Model[]{m, mp};
    }
    // test helper method to ensure all particles are equivalent during each test
    private static void assertParticlesEqual(List<Particle> a, List<Particle> b){
        assertEquals(a.size(), b.size(), "Size is different");

        List<Particle> sortedA = a.stream().sorted(Comparator.comparingDouble((Particle p)->p.x).thenComparingDouble(p->p.y)).toList();
        List<Particle> sortedB = b.stream().sorted(Comparator.comparingDouble((Particle p)->p.x).thenComparingDouble(p->p.y)).toList();
        for (int i=0; i <sortedA.size(); i++){
            Particle pa = sortedA.get(i);
            Particle pb = sortedB.get(i);
            assertEquals(pa.mass, pb.mass, "mass is different at" + i);
            assertEquals(pa.x, pb.x, "x is different at" + i);
            assertEquals(pa.y, pb.y, "y is different at" + i);
            assertEquals(pa.speedX, pb.speedX, "speedX is different at" + i);
            assertEquals(pa.speedY, pb.speedY, "speedY is different at" + i);
        }
    }
    @Test
    void testSingleStep(){
        List particles = List.of(new Particle(1.0, 0.1, 0.0, 100.0, 100.0),
                new Particle(1.0, -0.1, 0.0, 800.0, 800.0));
        var models = buildPair(particles);
        Model m = models[0];
        ModelParallel mp = (ModelParallel)models[1];
        m.step();
        mp.step();
        assertParticlesEqual(m.p, mp.p);
    }
    @Test
    void testMultipleSteps(){
        List particles = List.of(new Particle(1.0, 0.1, 0.0, 100.0, 100.0),
                new Particle(1.0, -0.1, 0.0, 800.0, 800.0));
        var models = buildPair(particles);
        Model m = models[0];
        ModelParallel mp = (ModelParallel)models[1];
        for(int i = 0; i< 10000; i++) {
            m.step();
            mp.step();
            assertParticlesEqual(m.p, mp.p);
        }
        assertParticlesEqual(m.p, mp.p);
    }
    @Test
    void testCollision(){
        List particles = List.of(new Particle(1.0, 0.5, 0.0, 399.5, 400.0),
                new Particle(1.0, -0.5, 0.0, 400.5, 400.0));
        var models = buildPair(particles);
        Model m = models[0];
        ModelParallel mp = (ModelParallel)models[1];
        for(int i = 0; i< 50; i++) {
            m.step();
            mp.step();
        }
        assertEquals(1, m.p.size());
        assertEquals(1, mp.p.size());
        assertParticlesEqual(m.p, mp.p);
    }
    @Test
    void testSpeed1() {
        int count = 1000;
        int steps = 100;
        List<Particle> particles = new ArrayList<>();
        Random rand = new Random(69);
        for (int i = 0; i < count; i++) {
            particles.add(new Particle(rand.nextDouble() * 10,
                    rand.nextDouble() - 0.5,
                    rand.nextDouble() - 0.5,
                    rand.nextDouble() * Model.size,
                    rand.nextDouble() * Model.size));
        }
        var models = buildPair(particles);
        Model m = models[0];
        ModelParallel mp = (ModelParallel) models[1];
        long startM = System.currentTimeMillis();
        for(int i = 0; i< 100000; i++) {
            m.step();
        }
        long finishM = System.currentTimeMillis() - startM;
        long startMP = System.currentTimeMillis();
        for(int i = 0; i< 100000; i++) {
            mp.step();
        }
        long finishMP = System.currentTimeMillis() - startMP;
        System.out.println("Model Time = " + finishM);
        System.out.println("Model Parallel Time = " + finishMP);
        assertParticlesEqual(m.p, mp.p);
    }
    @Test
    void testSpeed2() {
        int count = 1000;
        int steps = 100;
        List<Particle> particles = new ArrayList<>();
        Random rand = new Random(69);
        for (int i = 0; i < count; i++) {
            particles.add(new Particle(rand.nextDouble() * 10,
                    rand.nextDouble() - 0.5,
                    rand.nextDouble() - 0.5,
                    rand.nextDouble() * Model.size,
                    rand.nextDouble() * Model.size));
        }
        var models = buildPair(particles);
        Model m = models[0];
        ModelParallel mp = (ModelParallel) models[1];
        long startMP = System.currentTimeMillis();
        for(int i = 0; i< 100000; i++) {
            mp.step();
        }
        long finishMP = System.currentTimeMillis() - startMP;
        long startM = System.currentTimeMillis();
        for(int i = 0; i< 100000; i++) {
            m.step();
        }
        long finishM = System.currentTimeMillis() - startM;
        System.out.println("Model Time = " + finishM);
        System.out.println("Model Parallel Time = " + finishMP);
        assertParticlesEqual(m.p, mp.p);
    }
}
