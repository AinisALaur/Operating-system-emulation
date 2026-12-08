package org.example.Kernel.Resource;

import java.util.ArrayList;

public class ResourceList {
  private final ArrayList<Resource> resources;

  public ResourceList() {
    this.resources = new ArrayList<>();
  }

  public void addResource(Resource resource) {
    resources.add(resource);
  }

  public void removeResource(Resource resource) {
    resources.remove(resource);
  }

  public Resource getResource(int index) {
    if (index < 0 || index >= resources.size()) {
      throw new IndexOutOfBoundsException("Invalid resource index");
    }
    return resources.get(index);
  }

  public ArrayList<Resource> getResources() {
    return resources;
  }

  public int getResourceCount() {
    return resources.size();
  }
}
