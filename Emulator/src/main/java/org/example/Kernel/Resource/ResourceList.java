package org.example.Kernel.Resource;

import java.util.ArrayList;

public class ResourceList {
  private final ArrayList<Resource> resources = new ArrayList<>();

  public void addResource(Resource resource) {
    resources.add(resource);
  }

  public void removeResource(Resource resource) {
    resources.remove(resource);
  }

  public Resource getResource(int index) {
    return resources.get(index); // already throws if index is invalid
  }

  public ArrayList<Resource> getResources() {
    return resources;
  }

  public int getResourceCount() {
    return resources.size();
  }
}
