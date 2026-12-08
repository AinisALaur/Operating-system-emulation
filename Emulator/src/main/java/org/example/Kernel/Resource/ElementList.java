package org.example.Kernel.Resource;

import java.util.ArrayList;

public class ElementList {
  private ArrayList<Element> resourceElements;

  public ElementList() {
    resourceElements = new ArrayList<Element>();
  }

  public void addResourceElement(Element element) {
    resourceElements.add(element);
  }

  public void removeResourceElement(Element element) {
    resourceElements.remove(element);
  }

  public ArrayList<Element> getResourceElements() {
    return resourceElements;
  }

  public Element getResourceElement(int index) {
    if (index < 0 || index >= resourceElements.size()) {
      throw new IndexOutOfBoundsException("Invalid resource element index");
    }
    return resourceElements.get(index);
  }

  public int getResourceElementCount() {
    return resourceElements.size();
  }
}
