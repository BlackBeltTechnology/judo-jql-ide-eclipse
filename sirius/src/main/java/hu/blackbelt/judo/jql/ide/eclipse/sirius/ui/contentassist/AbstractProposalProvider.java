package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.List;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.jface.viewers.StyledString;
import org.eclipse.sirius.diagram.business.internal.metamodel.helper.GetDefaultStyle;
import org.eclipse.swt.custom.StyledText;
import org.eclipse.xtext.ui.editor.contentassist.PrefixMatcher;

import hu.blackbelt.judo.meta.expression.TypeName;
import hu.blackbelt.judo.meta.expression.adapters.esm.EsmModelAdapter;
import hu.blackbelt.judo.meta.expression.util.builder.TypeNameBuilder;

public abstract class AbstractProposalProvider<T extends AbstractProposalProviderContext> {

	protected T context;
	protected EObject xtextModel;

	public AbstractProposalProvider(EObject model, T context) {
		this.xtextModel = model;
		this.context = context;
	}

	public abstract List<Proposal> getProposals();

	public static class Proposal {
		
		public static final int MAX_PRIORITY = 10000;
		
		private String text;
		private String displayText;
		private String prefix;
		private int priority;
		private String image;
		private String additionalInfo;
		private int cursorPosition;

		private PrefixMatcher prefixMatcher = new PrefixMatcher() {
			@Override
			public boolean isCandidateMatchingPrefix(String name, String prefix) {
				return name.contains(prefix);
			}
		};

		public static class Builder {

			private Proposal proposal = new Proposal();

			public Builder withText(String text) {
				proposal.text = text;
				return this;
			}

			public Builder withDisplayText(String text) {
				proposal.displayText = text;
				return this;
			}

			public Builder withPrefix(String prefix) {
				proposal.prefix = prefix;
				return this;
			}

			public Builder withPriority(int priority) {
				proposal.priority = priority;
				return this;
			}

			public Builder withImage(String image) {
				proposal.image = image;
				return this;
			}
			
			public Builder withAdditionalInfo(String additionalInfo) {
				proposal.additionalInfo = additionalInfo;
				return this;
			}

			public Proposal build() {
				if (proposal.displayText == null) {
					if (proposal.prefix != null) {
						proposal.displayText = proposal.prefix + proposal.text;
					} else {
						proposal.displayText = proposal.text;
					}
				}
				int cursorPosition = proposal.text.indexOf('|');
				if (cursorPosition == -1) {
					cursorPosition = proposal.text.length();
				} else {
					proposal.text = proposal.text.replaceAll("\\|", "");
				}
				proposal.cursorPosition = cursorPosition;
				proposal.displayText = proposal.displayText.replaceAll("</?.*?>", "");
				return proposal;
			}
		}

		public String getText() {
			return text;
		}

		public String getDisplayText() {
			return displayText;
		}

		public String getPrefix() {
			return prefix;
		}

		public int getPriority() {
			return priority;
		}

		public String getImage() {
			return image;
		}

		public PrefixMatcher getPrefixMatcher() {
			return prefixMatcher;
		}
		
		public String getAdditionalInfo() {
			return additionalInfo;
		}

		public int getCursorPosition() {
			return cursorPosition;
		}

	}

}
