package de.dlr.gitlab.fame.agent.input;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import java.util.Random;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.Test;
import de.dlr.gitlab.fame.agent.input.Detail.DataType;
import de.dlr.gitlab.fame.testUtils.AccessPrivates;
import de.dlr.gitlab.fame.testUtils.RandDetail;

/** Tests of ParameterTreeBuilder
 * 
 * I flow two test strategies (1) contract oriented and (2) usage oriented. For this class, when nothing specified it is usage oriented.
 * 
 * @author A. Achraf El Ghazi and Christoph Schimeczek */

public class ParameterTreeBuilderTest {
	Random rand = new Random();
	int maxNameLength = 5;
	boolean useLettersForNames = true;
	boolean useNumbersForNames = false;
	int maxChiledrenNumber = 10;
	int maxTreeDepth = 10;

	public String randName() {
		return RandomStringUtils.random(maxNameLength, useLettersForNames, useNumbersForNames);
	}

	public String[] randNames() {
		int arrayLength = rand.nextInt(10);
		String[] names = new String[arrayLength];
		for (int i = 0; i < arrayLength; i++) {
			names[i] = randName();
		}
		return names;
	}

	public ParameterTreeBuilder randParameterTB() {
		ParameterTreeBuilder parameterTreeBuilder = ParameterTree.builder(RandDetail.pick());
		return randParameterTB(parameterTreeBuilder);
	}

	public ParameterTreeBuilder randParameterTB(ParameterTreeBuilder parameterTreeBuilder) {
		int randChildNummer = rand.nextInt(maxChiledrenNumber);
		for (int i = 0; i < randChildNummer; i++) {
			int randTreeDepth = rand.nextInt(maxTreeDepth);
			for (int j = 0; j < randTreeDepth; j++) {
				parameterTreeBuilder.addLower(RandDetail.pick(), randName());
			}
			parameterTreeBuilder.up(randTreeDepth);
		}
		return parameterTreeBuilder;
	}

	Detail detail0 = RandDetail.pick();
	Detail detail1 = RandDetail.pick();
	Detail detail2 = RandDetail.pick();
	Detail detail20 = RandDetail.pick();
	Detail detail21 = RandDetail.pick();
	Detail detail22 = RandDetail.pick();
	Detail detail3 = RandDetail.pick();
	Detail detail4 = RandDetail.pick();
	String name1 = randName();
	String name2 = randName();
	String name20 = randName();
	String name21 = randName();
	String name22 = randName();
	String name3 = randName();
	String name4 = randName();
	String name41 = randName();
	String name42 = randName();

	@Test
	public void testBuildWithDetailFail() {
		RuntimeException re = assertThrows(RuntimeException.class,
				() -> ParameterTree.builder(Detail.set(DataType.ENUM)).build());
		assertEquals(DetailBuilder.ENUM_NOT_OK, re.getMessage());
	}

	@Test
	public void testBuildWithDetailCorrect() {
		for (DataType t : DataType.values()) {
			if (t != DataType.ENUM) {
				Detail detail = Detail.set(t).build();
				ParameterTreeBuilder parameterTreeBuilder = ParameterTree.builder(detail);
				ParameterTree parameterTree = parameterTreeBuilder.build();
				assertEquals(parameterTree.getName(), null);
				assertEquals(parameterTree.getDetail(), detail);
				assertEquals(parameterTree.root(), parameterTree);
				assertEquals(parameterTree.parent, null);
			}
		}
	}

	@Test
	public void testAddWithDetailAndNamesCorrect() {
		String[] names = {"name1", "name2", "name3"};
		ParameterTreeBuilder parameterTreeBuilder = ParameterTree.builder(detail0);
		ParameterTreeBuilder parameterTreeBuilderForSanitise = ParameterTree.builder();
		parameterTreeBuilder.add((Detail) null, names);
		ParameterTree parameterTree = parameterTreeBuilder.build();
		assertEquals(parameterTree.getDetail(), detail0);
		assertEquals(parameterTree.getInnerParameters().size(), names.length);
		for (int i = 0; i < parameterTree.getInnerParameters().size(); i++) {
			String sanitisedName = (String) AccessPrivates.callPrivateMethodOn("sanitise", parameterTreeBuilderForSanitise,
					names[i]);
			assertEquals(parameterTree.getInnerParameters().get(i).getName(), sanitisedName);
			assertEquals(parameterTree.getInnerParameters().get(i).getDetail(), detail0);
		}
	}

	@Test
	public void testAddFail() {
		ParameterTreeBuilder parameterTreeBuilder = ParameterTree.builder();
		RuntimeException re = assertThrows(RuntimeException.class, () -> parameterTreeBuilder.add(detail1, name1, null));
		assertEquals(ParameterTreeBuilder.EX_NO_NAME, re.getMessage());

		ParameterTreeBuilder parameterTreeBuilder2 = ParameterTree.builder();
		re = assertThrows(RuntimeException.class, () -> parameterTreeBuilder2.addLower(detail1, ""));
		assertEquals(ParameterTreeBuilder.EX_NO_NAME, re.getMessage());

		ParameterTreeBuilder parameterTreeBuilder3 = ParameterTree.builder();
		re = assertThrows(RuntimeException.class, () -> parameterTreeBuilder3.addLower(detail1, name1).add(name1).add(name2).add(name1));
		assertEquals(ParameterTreeBuilder.EX_DOUBLE_USE + name1, re.getMessage());
	}

	@Test
	public void testAddWithNamesCorrect() {
		String[] names = {"name1", "name2", "name3"};
		ParameterTreeBuilder parameterTreeBuilder = ParameterTree.builder(detail0);
		parameterTreeBuilder.add(names);
		ParameterTree parameterTree = parameterTreeBuilder.build();
		
		assertEquals(parameterTree.getName(), null);
		assertEquals(parameterTree.getDetail(), detail0);
		assertEquals(parameterTree.parent, null);
		assertEquals(parameterTree.getInnerParameters().size(), names.length);
		
		ParameterTreeBuilder parameterTreeBuilderForSanitise = ParameterTree.builder();
		for (int i = 0; i < parameterTree.getInnerParameters().size(); i++) {
			String sanitisedName = (String) AccessPrivates.callPrivateMethodOn("sanitise", parameterTreeBuilderForSanitise, names[i]);
			assertEquals(parameterTree.getInnerParameters().get(i).getName(), sanitisedName);
			assertEquals(parameterTree.getInnerParameters().get(i).getDetail(), detail0);
		}
	}

	@Test
	public void testAddWithParameterTreeAndNameCorrect() {

		// Contract oriented test
		ParameterTreeBuilder caller = randParameterTB();
		ParameterTree input1 = randParameterTB().build();
		String input2 = randName();
		ParameterTreeBuilder result = caller.add(input1, input2);
		assertEquals(result, caller);

		// Usage oriented test
		ParameterTreeBuilder parameterTreeBuilder = ParameterTree.builder();
		parameterTreeBuilder.add(detail21, name21);
		parameterTreeBuilder.add(detail22, name22);
		ParameterTree tmpParameterTree = parameterTreeBuilder.build();

		parameterTreeBuilder = ParameterTree.builder();
		parameterTreeBuilder.add(detail1, name1);
		parameterTreeBuilder.addLower(detail2, name2);
		parameterTreeBuilder.add(tmpParameterTree, name20);
		ParameterTree parameterTree = parameterTreeBuilder.build();

		assertEquals(parameterTree.getName(), null);
		assertEquals(parameterTree.getDetail(), null);
		assertEquals(parameterTree.parent, null);
		assertEquals(parameterTree.getInnerParameters().size(), 2);

		assertEquals(parameterTree.getInnerParameters().get(0).getName(), name1);
		assertEquals(parameterTree.getInnerParameters().get(0).getDetail(), detail1);
		assertEquals(parameterTree.getInnerParameters().get(0).parent.getName(), null);
		assertEquals(parameterTree.getInnerParameters().get(0).parent.getDetail(), null);
		assertEquals(parameterTree.getInnerParameters().get(0).parent.parent, null);
		assertEquals(parameterTree.getInnerParameters().get(0).getInnerParameters().size(), 0);

		assertEquals(parameterTree.getInnerParameters().get(1).getName(), name2);
		assertEquals(parameterTree.getInnerParameters().get(1).getDetail(), detail2);
		assertEquals(parameterTree.getInnerParameters().get(1).parent.getName(), null);
		assertEquals(parameterTree.getInnerParameters().get(1).parent.getDetail(), null);
		assertEquals(parameterTree.getInnerParameters().get(1).parent.parent, null);
		assertEquals(parameterTree.getInnerParameters().get(1).getInnerParameters().size(), 1);

		assertEquals(parameterTree.getInnerParameters().get(1).getInnerParameters().get(0).getName(), name20);
		assertEquals(parameterTree.getInnerParameters().get(1).getInnerParameters().get(0).getDetail(), detail2);
		assertEquals(parameterTree.getInnerParameters().get(1).getInnerParameters().get(0).parent.getName(), name2);
		assertEquals(parameterTree.getInnerParameters().get(1).getInnerParameters().get(0).parent.getDetail(), detail2);
		// ... and up to the root

		assertEquals(
				parameterTree.getInnerParameters().get(1).getInnerParameters().get(0).getInnerParameters().get(0).getName(), name21);
		assertEquals(
				parameterTree.getInnerParameters().get(1).getInnerParameters().get(0).getInnerParameters().get(0).getDetail(),detail21);
		assertEquals(
				parameterTree.getInnerParameters().get(1).getInnerParameters().get(0).getInnerParameters().get(0).parent.getName(), name20);
		assertEquals(
				parameterTree.getInnerParameters().get(1).getInnerParameters().get(0).getInnerParameters().get(0).parent.getDetail(), detail2);
		// ... and up to the root

		assertEquals(
				parameterTree.getInnerParameters().get(1).getInnerParameters().get(0).getInnerParameters().get(1).getName(), name22);
		assertEquals(
				parameterTree.getInnerParameters().get(1).getInnerParameters().get(0).getInnerParameters().get(1).getDetail(), detail22);
		assertEquals(
				parameterTree.getInnerParameters().get(1).getInnerParameters().get(0).getInnerParameters().get(1).parent.getName(), name20);
		assertEquals(
				parameterTree.getInnerParameters().get(1).getInnerParameters().get(0).getInnerParameters().get(1).parent.getDetail(), detail2);
		// ... and up to the root

	}

	@Test
	public void testAddLowerWithDetailCorrect() {
		ParameterTreeBuilder parameterTreeBuilder = ParameterTree.builder(detail0);
		parameterTreeBuilder.addLower(detail1, name1);
		ParameterTree parameterTree = parameterTreeBuilder.build();
		ParameterTreeBuilder parameterTreeBuilderForSanitise = ParameterTree.builder();
		String sanitisedName = (String) AccessPrivates.callPrivateMethodOn("sanitise", parameterTreeBuilderForSanitise, name1);
		
		assertEquals(parameterTree.getDetail(), detail0);
		assertEquals(parameterTree.getName(), null);
		assertEquals(parameterTree.parent, null);
		assertEquals(parameterTree.getInnerParameters().size(), 1);
		assertEquals(parameterTree.getInnerParameters().get(0).getName(), sanitisedName);
		assertEquals(parameterTree.getInnerParameters().get(0).getDetail(), detail1);
	}

	@Test
	public void testAddLowerCorrect() {
		ParameterTreeBuilder parameterTreeBuilder = ParameterTree.builder(detail0);
		parameterTreeBuilder.addLower(name1);
		ParameterTree parameterTree = parameterTreeBuilder.build();
		ParameterTreeBuilder parameterTreeBuilderForSanitise = ParameterTree.builder();
		String sanitisedName = (String) AccessPrivates.callPrivateMethodOn("sanitise", parameterTreeBuilderForSanitise, name1);

		assertEquals(parameterTree.getDetail(), detail0);
		assertEquals(parameterTree.getName(), null);
		assertEquals(parameterTree.parent, null);
		assertEquals(parameterTree.getInnerParameters().size(), 1);
		assertEquals(parameterTree.getInnerParameters().get(0).getName(), sanitisedName);
		assertEquals(parameterTree.getInnerParameters().get(0).getDetail(), detail0);
	}

	@Test
	public void testUpCorrect() {
		ParameterTreeBuilder parameterTreeBuilder = ParameterTree.builder(detail0);
		parameterTreeBuilder.addLower(detail1, name1);
		parameterTreeBuilder.up();
		parameterTreeBuilder.addLower(detail2, name2);
		ParameterTree parameterTree = parameterTreeBuilder.build();

		assertEquals(parameterTree.getName(), null);
		assertEquals(parameterTree.getDetail(), detail0);
		assertEquals(parameterTree.parent, null);
		assertEquals(parameterTree.getInnerParameters().size(), 2);
		assertEquals(parameterTree.getInnerParameters().get(0).parent.getName(), null);
		assertEquals(parameterTree.getInnerParameters().get(0).parent.getDetail(), detail0);
		assertEquals(parameterTree.getInnerParameters().get(0).parent.parent, null);
		assertEquals(parameterTree.getInnerParameters().get(0).parent.getInnerParameters().size(), 2);
		assertEquals(parameterTree.getInnerParameters().get(0).getName(), name1);
		assertEquals(parameterTree.getInnerParameters().get(0).getDetail(), detail1);
		assertEquals(parameterTree.getInnerParameters().get(1).parent.getName(), null);
		assertEquals(parameterTree.getInnerParameters().get(1).parent.getDetail(), detail0);
		assertEquals(parameterTree.getInnerParameters().get(1).parent.parent, null);
		assertEquals(parameterTree.getInnerParameters().get(1).parent.getInnerParameters().size(), 2);
		assertEquals(parameterTree.getInnerParameters().get(1).getName(), name2);
		assertEquals(parameterTree.getInnerParameters().get(1).getDetail(), detail2);

		detail0 = RandDetail.pick();
		detail1 = RandDetail.pick();
		detail2 = RandDetail.pick();
		parameterTreeBuilder = ParameterTree.builder(detail0);
		parameterTreeBuilder.add(detail1, name1);
		parameterTreeBuilder.add(detail2, name2);
		parameterTree = parameterTreeBuilder.build();

		assertEquals(parameterTree.getName(), null);
		assertEquals(parameterTree.getDetail(), detail0);
		assertEquals(parameterTree.parent, null);
		assertEquals(parameterTree.getInnerParameters().size(), 2);
		assertEquals(parameterTree.getInnerParameters().get(0).parent.getName(), null);
		assertEquals(parameterTree.getInnerParameters().get(0).parent.getDetail(), detail0);
		assertEquals(parameterTree.getInnerParameters().get(0).parent.parent, null);
		assertEquals(parameterTree.getInnerParameters().get(0).parent.getInnerParameters().size(), 2);
		assertEquals(parameterTree.getInnerParameters().get(0).getName(), name1);
		assertEquals(parameterTree.getInnerParameters().get(0).getDetail(), detail1);
		assertEquals(parameterTree.getInnerParameters().get(1).parent.getName(), null);
		assertEquals(parameterTree.getInnerParameters().get(1).parent.getDetail(), detail0);
		assertEquals(parameterTree.getInnerParameters().get(1).parent.parent, null);
		assertEquals(parameterTree.getInnerParameters().get(1).parent.getInnerParameters().size(), 2);
		assertEquals(parameterTree.getInnerParameters().get(1).getName(), name2);
		assertEquals(parameterTree.getInnerParameters().get(1).getDetail(), detail2);

	}

	@Test
	public void testUpWithIndexCorrect() {
		ParameterTreeBuilder parameterTreeBuilder = ParameterTree.builder(detail0);
		parameterTreeBuilder.addLower(detail1, name1);
		parameterTreeBuilder.addLower(detail2, name2);
		parameterTreeBuilder.addLower(detail3, name3);
		parameterTreeBuilder.up(2);
		parameterTreeBuilder.addLower(detail4, name4);
		ParameterTree parameterTree = parameterTreeBuilder.build();

		assertEquals(parameterTree.getName(), null);
		assertEquals(parameterTree.getDetail(), detail0);
		assertEquals(parameterTree.parent, null);

		assertEquals(parameterTree.getInnerParameters().size(), 1);

		assertEquals(parameterTree.getInnerParameters().get(0).getName(), name1);
		assertEquals(parameterTree.getInnerParameters().get(0).getDetail(), detail1);
		assertEquals(parameterTree.getInnerParameters().get(0).parent.getName(), null);
		assertEquals(parameterTree.getInnerParameters().get(0).parent.getDetail(), detail0);
		assertEquals(parameterTree.getInnerParameters().get(0).parent.parent, null);
		assertEquals(parameterTree.getInnerParameters().get(0).parent.getInnerParameters().size(), 1);

		assertEquals(parameterTree.getInnerParameters().get(0).getInnerParameters().size(), 2);
		assertEquals(parameterTree.getInnerParameters().get(0).getInnerParameters().get(0).getDetail(), detail2);
		assertEquals(parameterTree.getInnerParameters().get(0).getInnerParameters().get(0).parent.getName(), name1);
		assertEquals(parameterTree.getInnerParameters().get(0).getInnerParameters().get(0).parent.getDetail(), detail1);
		// ... and up to the root
		assertEquals(parameterTree.getInnerParameters().get(0).getInnerParameters().get(0).getInnerParameters().size(), 1);

		assertEquals(
				parameterTree.getInnerParameters().get(0).getInnerParameters().get(0).getInnerParameters().get(0).getName(), name3);
		assertEquals(
				parameterTree.getInnerParameters().get(0).getInnerParameters().get(0).getInnerParameters().get(0).getDetail(), detail3);
		assertEquals(
				parameterTree.getInnerParameters().get(0).getInnerParameters().get(0).getInnerParameters().get(0).parent.getName(), name2);
		assertEquals(
				parameterTree.getInnerParameters().get(0).getInnerParameters().get(0).getInnerParameters().get(0).parent.getDetail(), detail2);
		// ... and up to the root
		assertEquals(parameterTree.getInnerParameters().get(0).getInnerParameters().get(0).getInnerParameters().get(0).getInnerParameters().size(), 0);

		assertEquals(parameterTree.getInnerParameters().get(0).getInnerParameters().get(1).getName(), name4);
		assertEquals(parameterTree.getInnerParameters().get(0).getInnerParameters().get(1).getDetail(), detail4);
		assertEquals(parameterTree.getInnerParameters().get(0).getInnerParameters().get(1).parent.getName(), name1);
		assertEquals(parameterTree.getInnerParameters().get(0).getInnerParameters().get(1).parent.getDetail(), detail1);
		// ... and up to the root
		assertEquals(parameterTree.getInnerParameters().get(0).getInnerParameters().get(1).getInnerParameters().size(), 0);
	}

	@Test
	public void testUpWithIndexFail() {
		ParameterTreeBuilder parameterTreeBuilder = ParameterTree.builder(detail0);
		parameterTreeBuilder.addLower(detail1, name1);
		parameterTreeBuilder.addLower(detail2, name2);

		RuntimeException re = assertThrows(RuntimeException.class, () -> parameterTreeBuilder.up(-1));
		assertEquals(ParameterTreeBuilder.EX_POSITIVE_LEVEL, re.getMessage());
	}
}
