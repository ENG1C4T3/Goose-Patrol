@startuml
class Entity {
   - sprite: Sprite
   - collision: Circle
   - position: Vector2 
   - rotation: float 

   + Entity(postition: Vector2, radius:float, texture: Texture)

   + getSprite(): Sprite
   + getCollision(): Circle
   + getPosition(): Vector2
   + getRotation(): float
   + setPosition(position: Vector2)
   + setRotation(rotation: float)

   + moveFacing(distance: float)
   + setTexture(texture: Texture)
  
   + //tick()//

}

class Goose {
   - notHealth: float
   - notHealthMax: float

   + Goose()

   + getNotHealth(): float
   + changeNotHealth(amount: float)



}

class Student{

}

class Item{

}

class Projectile{

}

Entity <|-- Goose
Entity <|-- Item
Entity <|-- Student
Entity <|-- Projectile

@enduml
