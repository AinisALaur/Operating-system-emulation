package org.example.Kernel;
import java.util.ArrayList;

public class ResourceElementList {
  private ArrayList<ResourceElement> resourceElements;

  public ResourceElementList() {
    resourceElements = new ArrayList<ResourceElement>();
  }

  public void addResourceElement(ResourceElement element) {
    resourceElements.add(element);
  }

  public void removeResourceElement(ResourceElement element) {
    resourceElements.remove(element);
  }

  public ArrayList<ResourceElement> getResourceElements() {
    return resourceElements;
  }

  public ResourceElement getResourceElement(int index) {
    if (index < 0 || index >= resourceElements.size()) {
      throw new IndexOutOfBoundsException("Invalid resource element index");
    }
    return resourceElements.get(index);
  }

  public int getResourceElementCount() {
    return resourceElements.size();
  }
}
