package edu.uob.LoaderParser;

import edu.uob.Actions.GameAction;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import org.w3c.dom.Document;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ActionLoader {

    //load xml file, return List of GameAction
    public List<GameAction> loadActions (File actionsFile){
        try {
            DocumentBuilder actionBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document actionDocument = actionBuilder.parse(actionsFile);
            Element root = actionDocument.getDocumentElement();
            NodeList actionNodes = root.getElementsByTagName("action");
            List<GameAction> actionsList = new ArrayList<>();
            for (int i = 0; i < actionNodes.getLength(); i++) {
                Element actionElement = (Element) actionNodes.item(i);
                Set<String> triggers = loadActionTextValues(actionElement, "triggers", "keyphrase");
                Set<String> subjects = loadActionTextValues(actionElement, "subjects", "entity");
                Set<String> consumed = loadActionTextValues(actionElement, "consumed", "entity");
                Set<String> produced = loadActionTextValues(actionElement, "produced", "entity");
                String narration = loadNarration(actionElement);
                GameAction gameAction = new GameAction(triggers, subjects, consumed, produced, narration);
                actionsList.add(gameAction);
            }
            return actionsList;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private Set<String> loadActionTextValues(Element actionElement, String groupTagName, String item){
        Set<String> stringSet = new HashSet<>();
        //find group (trigger subject...)
        Node groupNode = actionElement.getElementsByTagName(groupTagName).item(0);
        Element groupElement = (Element) groupNode;
        //return empty set if group is null
        if (groupElement == null){
            return stringSet;
        }
        //find item
        NodeList itemList = groupElement.getElementsByTagName(item);
        for (int i = 0; i < itemList.getLength(); i++) {
            String normalizedValue = itemList.item(i).getTextContent().toLowerCase().trim();
            if (!normalizedValue.isEmpty()){
                stringSet.add(normalizedValue);
            }
        }
        return stringSet;
    }

    private String loadNarration(Element actionElement){
        NodeList narrationNodes = actionElement.getElementsByTagName("narration");
        if (narrationNodes.getLength() == 0){
            return "";
        }
        return narrationNodes.item(0).getTextContent().trim();
    }
}
