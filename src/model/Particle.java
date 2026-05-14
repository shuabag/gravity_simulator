package model;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedDeque;

public class Particle {
  public Particle(double mass, double speedX, double speedY, double x, double y){
    this.mass = mass;
    this.speedX = speedX;
    this.speedY = speedY;
    this.newSpeedX = speedX;
    this.newSpeedY = speedY;
    this.x = x;
    this.y = y;
    }
  public ConcurrentLinkedDeque<Particle> impacting=new ConcurrentLinkedDeque<>();
  public double mass;
  public double speedX;
  public double speedY;
  public double x;
  public double y;
  public double newSpeedX;
  public double newSpeedY;
  public void move(){
    this.speedX = newSpeedX;
    this.speedY = newSpeedY;
    x+=speedX/(Model.timeFrame);
    y+=speedY/(Model.timeFrame);
    //uncomment the following to have particle bouncing on the boundary
    //if(this.x<0){this.speedX*=-1;}
    //if(this.y<0){this.speedY*=-1;}
    //if(this.x>Model.size){this.speedX*=-1;}
    //if(this.y>Model.size){this.speedY*=-1;}
    }
  public  boolean isImpact(double dist,double otherMass){
    if(Double.isNaN(dist)){ return true; }
    double distMass=Math.sqrt(mass)+Math.sqrt(otherMass);
    return dist<distMass*distMass;
    }
  public  boolean isImpact(Iterable<Particle> ps){
    for(Particle p:ps){
      if(this==p){ continue; }
      double dist=distance2(p);
      if(isImpact(dist,p.mass)){ return true; }
      }
    return false;
    }
  public double distance2(Particle p){
    double distX=this.x-p.x;
    double distY=this.y-p.y;
    return distX*distX+distY*distY;
    }
  public void interact(Model m){
    impacting.clear();
    for(Particle p:m.p){
      if(p==this) {continue;}
      double dirX=-Math.signum(this.x-p.x);
      double dirY=-Math.signum(this.y-p.y);
      double dist=distance2(p);//this is already distance^2
      if(isImpact(dist,p.mass)){ this.impacting.add(p);continue; }
      dirX=p.mass*Model.gravitationalConstant*dirX/(dist*Model.timeFrame);
      dirY=p.mass*Model.gravitationalConstant*dirY/(dist*Model.timeFrame);
      assert this.newSpeedX<=Model.lightSpeed:this.newSpeedX;
      assert this.newSpeedY<=Model.lightSpeed:this.newSpeedY;
      double newSpeedX=this.newSpeedX+dirX;
      newSpeedX/=(1+(this.newSpeedX*dirX)/Model.lightSpeed);
      double newSpeedY=this.newSpeedY+dirY;
      newSpeedY/=(1+(this.newSpeedY*dirY)/Model.lightSpeed);
      if(!Double.isNaN(dirX)){ this.newSpeedX=newSpeedX; }
      if(!Double.isNaN(dirY)){ this.newSpeedY=newSpeedY; }
      }
    }
  }